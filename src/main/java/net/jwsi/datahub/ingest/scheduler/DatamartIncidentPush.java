package net.jwsi.datahub.ingest.scheduler;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedDeque;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.dao.InvalidDataAccessResourceUsageException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.incident.dto.IncidentNotice;
import net.jwsi.datahub.incident.mapper.IncidentMapper;
import net.jwsi.datahub.incident.vo.IncidentNoticeRow;
import net.jwsi.datahub.ingest.client.DatamartClient;
import net.jwsi.datahub.risk.RiskGrade;
import net.jwsi.datahub.risk.SituationCode;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatamartIncidentPush {
    static final int MAX_PENDING = 1000;
    static final int LOOKUP_SIZE = 500;
    static final long RECOVER_RETRY_MS = 60000;

    private final DatamartClient datamart;
    private final IncidentMapper incidentMapper;
    private final DatahubProperties properties;
    private final Deque<IncidentNotice> pending = new ConcurrentLinkedDeque<>();
    private boolean failing;
    private boolean recovered;
    private boolean recoverFailing;
    private long nextRecoverAt;
    long recoverRetryMs = RECOVER_RETRY_MS;

    @TransactionalEventListener(fallbackExecution = true)
    public void onNotice(IncidentNotice notice) {
        if (!datamart.incidentPushEnabled()) {
            return;
        }
        pending.addLast(notice);
        while (pending.size() > MAX_PENDING) {
            IncidentNotice dropped = pending.pollFirst();
            log.warn("최종 이벤트 데이터마트 적재 대기 초과로 제외: {}", dropped == null ? null : dropped.key());
        }
    }

    @Scheduled(fixedDelay = 5000, initialDelay = 5000)
    public synchronized void push() {
        if (!recovered && System.currentTimeMillis() >= nextRecoverAt) {
            recovered = recover();
            if (!recovered) {
                nextRecoverAt = System.currentTimeMillis() + recoverRetryMs;
            }
        }
        IncidentNotice next;
        while ((next = pending.peekFirst()) != null) {
            try {
                IncidentNoticeRow row = incidentMapper.selectNotice(next.fnlevtNo());
                if (row == null) {
                    pending.remove(next);
                    log.warn("최종 이벤트 데이터마트 적재 대상 없음: {}", next.key());
                    continue;
                }
                datamart.insertIncident(params(row, next, LocalDateTime.now()));
            } catch (DuplicateKeyException e) {
                pending.remove(next);
                log.info("최종 이벤트 데이터마트에 이미 적재됨: {}", next.key());
                continue;
            } catch (DataIntegrityViolationException | InvalidDataAccessResourceUsageException e) {
                pending.remove(next);
                log.error("최종 이벤트 데이터마트 적재 불가로 제외: {}", next.key(), e);
                continue;
            } catch (RuntimeException e) {
                if (!failing) {
                    log.warn("최종 이벤트 데이터마트 적재 실패, 다음 주기에 다시 시도 (대기 {}건)", pending.size(), e);
                }
                failing = true;
                return;
            }
            pending.remove(next);
            if (failing) {
                log.info("최종 이벤트 데이터마트 적재 재개");
                failing = false;
            }
            log.info("최종 이벤트 데이터마트 적재: #{} {}", next.fnlevtNo(), next.release() ? "해제" : "발생");
        }
    }

    static Map<String, Object> params(IncidentNoticeRow row, IncidentNotice notice, LocalDateTime now) {
        SituationCode situation = SituationCode.ofCode(row.getSttnCd());
        RiskGrade grade = RiskGrade.ofCode(row.getRiskLvlCd());
        String sttnNm = situation == null ? row.getSttnCd() : situation.label();
        String riskLvlNm = grade == null ? row.getRiskLvlCd() : grade.label();
        String place = place(row.getPkltNm(), row.getZoneNm());
        String result = Codes.statusName(row.getPrcsSttsCd());
        LocalDateTime released = row.getCmptnDt() == null ? now : row.getCmptnDt();
        Map<String, Object> p = new HashMap<>();
        p.put("fnlevtNo", row.getFnlevtNo());
        p.put("evtSttsCd", notice.sttsCd());
        p.put("evtSttsNm", notice.release() ? "해제" : "발생");
        p.put("prkMngId", row.getPrkMngId());
        p.put("pkltNm", row.getPkltNm());
        p.put("zoneId", row.getZoneId());
        p.put("zoneNm", row.getZoneNm());
        p.put("dvcMngNo", row.getDvcMngNo());
        p.put("dvcNm", row.getDvcNm());
        p.put("sttnCd", row.getSttnCd());
        p.put("sttnNm", sttnNm);
        p.put("riskLvlCd", row.getRiskLvlCd());
        p.put("riskLvlNm", riskLvlNm);
        p.put("riskScr", row.getRiskScr());
        p.put("evtCn", notice.release()
                ? place + " " + sttnNm + " 해제 (" + result + " 처리)"
                : place + " " + sttnNm + " 발생 (위험 단계 " + riskLvlNm + (row.getRiskScr() == null ? "" : ", " + row.getRiskScr() + "점") + ")");
        p.put("ocrnDt", Timestamp.valueOf(row.getOcrnDt()));
        p.put("rlseDt", notice.release() ? Timestamp.valueOf(released) : null);
        p.put("prcsRsltNm", notice.release() ? result : null);
        p.put("loadDt", Timestamp.valueOf(now));
        return p;
    }

    static String place(String pkltNm, String zoneNm) {
        if (zoneNm == null || zoneNm.isBlank()) {
            return pkltNm == null ? "" : pkltNm;
        }
        return pkltNm == null || zoneNm.contains(pkltNm) ? zoneNm : pkltNm + " " + zoneNm;
    }

    private boolean recover() {
        if (!datamart.incidentRecoveryEnabled()) {
            return true;
        }
        try {
            int hours = Math.max(1, properties.getDatamart().getIncidentRecoverHours());
            List<IncidentNoticeRow> recent = incidentMapper.selectNoticesSince(LocalDateTime.now().minusHours(hours));
            List<Long> numbers = recent.stream().map(IncidentNoticeRow::getFnlevtNo).toList();
            Set<String> known = new HashSet<>();
            for (int i = 0; i < numbers.size(); i += LOOKUP_SIZE) {
                known.addAll(datamart.existingIncidents(numbers.subList(i, Math.min(numbers.size(), i + LOOKUP_SIZE))));
            }
            pending.forEach(p -> known.add(p.key()));
            int added = 0;
            for (IncidentNoticeRow row : recent) {
                added += queueMissing(IncidentNotice.occurred(row.getFnlevtNo()), known);
                if (Codes.PRCS_DONE.equals(row.getPrcsSttsCd()) || Codes.PRCS_FALSE_ALARM.equals(row.getPrcsSttsCd())) {
                    added += queueMissing(IncidentNotice.released(row.getFnlevtNo()), known);
                }
            }
            if (added > 0) {
                log.info("최종 이벤트 데이터마트 미적재 {}건을 적재 대기열에 다시 올림 (최근 {}시간)", added, hours);
            }
            return true;
        } catch (InvalidDataAccessResourceUsageException | InvalidDataAccessApiUsageException
                | DataRetrievalFailureException e) {
            log.error("최종 이벤트 데이터마트 미적재 건 확인 불가, DATAMART_INCIDENT_EXISTS 를 확인하십시오", e);
            return true;
        } catch (RuntimeException e) {
            if (!recoverFailing) {
                log.warn("최종 이벤트 데이터마트 미적재 건 확인 실패, 1분 뒤 다시 확인", e);
            }
            recoverFailing = true;
            return false;
        }
    }

    private int queueMissing(IncidentNotice notice, Set<String> known) {
        if (pending.size() >= MAX_PENDING || !known.add(notice.key())) {
            return 0;
        }
        pending.addLast(notice);
        return 1;
    }

    int pendingCount() {
        return pending.size();
    }
}
