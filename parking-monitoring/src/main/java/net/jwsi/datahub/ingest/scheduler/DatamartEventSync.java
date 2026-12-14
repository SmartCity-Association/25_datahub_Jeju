package net.jwsi.datahub.ingest.scheduler;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.common.code.SensorKind;
import net.jwsi.datahub.common.util.DateTimes;
import net.jwsi.datahub.common.util.Texts;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.ingest.client.DatamartClient;
import net.jwsi.datahub.ingest.dto.CctvEventRequest;
import net.jwsi.datahub.ingest.dto.Co2InformationRequest;
import net.jwsi.datahub.ingest.dto.SoundEventRequest;
import net.jwsi.datahub.ingest.service.EventIngestService;
import net.jwsi.datahub.ingest.service.RawEventService;
import net.jwsi.datahub.master.service.DataLinkService;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatamartEventSync {
    static final long FUTURE_LIMIT_MIN = 10;

    private final DatamartClient datamart;
    private final EventIngestService ingestService;
    private final RawEventService rawEventService;
    private final DataLinkService dataLinkService;
    private final DatahubProperties properties;

    private final Map<SensorKind, LocalDateTime> lastRead = new EnumMap<>(SensorKind.class);
    private final Map<SensorKind, LocalDateTime> started = new EnumMap<>(SensorKind.class);
    private final Map<SensorKind, Map<String, LocalDateTime>> seen = new EnumMap<>(SensorKind.class);
    private final Map<SensorKind, Boolean> failing = new EnumMap<>(SensorKind.class);

    @Scheduled(fixedDelayString = "${datahub.datamart.event-interval-ms:10000}", initialDelay = 15000)
    public void scheduled() {
        boolean linked = false;
        String error = null;
        for (SensorKind kind : SensorKind.values()) {
            String query = datamart.eventQuery(kind);
            if (query == null) {
                continue;
            }
            linked = true;
            try {
                sync(kind, query);
                failing.remove(kind);
            } catch (RuntimeException e) {
                if (failing.put(kind, Boolean.TRUE) == null) {
                    log.warn("{} 이벤트 연계 실패", kind.label(), e);
                } else {
                    log.warn("{} 이벤트 연계 실패 지속 ({})", kind.label(), e.getClass().getSimpleName());
                }
                error = kind.label() + " 이벤트 연계 실패(" + e.getClass().getSimpleName() + ")";
            }
        }
        if (linked) {
            dataLinkService.updateStatus(Codes.LINK_TYPE_EVENT, error == null ? Codes.LINK_NORMAL : Codes.LINK_ERROR,
                    error);
        }
    }

    public void sync(SensorKind kind, String query) {
        LocalDateTime from = fromDt(kind);
        Map<String, LocalDateTime> known = seen.computeIfAbsent(kind, k -> new HashMap<>());
        known.values().removeIf(at -> !at.isAfter(from));
        List<Map<String, Object>> rows = datamart.events(query, from);
        LocalDateTime futureLimit = LocalDateTime.now().plusMinutes(FUTURE_LIMIT_MIN);
        int fresh = 0;
        int stored = 0;
        for (Map<String, Object> row : rows) {
            LocalDateTime occurredAt = DateTimes.toLocal(row.get(kind == SensorKind.CO2 ? "REFERENCE_DT" : "OCCR_DT"));
            if (occurredAt == null) {
                continue;
            }
            String key = String.valueOf(row);
            if (known.containsKey(key)) {
                continue;
            }
            if (occurredAt.isAfter(futureLimit)) {
                known.put(key, occurredAt);
                log.warn("{} 이벤트 제외: 발생일시가 현재보다 {}분 넘게 앞섬. 장치 {}, 발생 {}", kind.label(),
                        FUTURE_LIMIT_MIN, deviceNo(kind, row), occurredAt);
                continue;
            }
            fresh++;
            try {
                ingest(kind, row, occurredAt.toString());
                stored++;
            } catch (DataAccessResourceFailureException | TransientDataAccessException e) {
                throw e;
            } catch (ApiException e) {
                log.warn("{} 이벤트 제외: {} (발생 {})", kind.label(), e.getMessage(), occurredAt);
            } catch (RuntimeException e) {
                log.warn("{} 이벤트 제외: 장치 {}, 발생 {}", kind.label(), deviceNo(kind, row), occurredAt, e);
            }
            known.put(key, occurredAt);
            lastRead.merge(kind, occurredAt, (prev, next) -> next.isAfter(prev) ? next : prev);
        }
        if (fresh > 0) {
            log.info("{} 이벤트 조회: {}건, 저장 {}건", kind.label(), fresh, stored);
        }
    }

    private LocalDateTime fromDt(SensorKind kind) {
        DatahubProperties.Datamart cfg = properties.getDatamart();
        LocalDateTime floor = LocalDateTime.now().minusMinutes(cfg.getEventLookbackMin());
        LocalDateTime start = started.get(kind);
        if (start == null) {
            LocalDateTime stored = rawEventService.lastOccurredAt(kind);
            start = stored != null && stored.isAfter(floor) ? stored : floor;
            started.put(kind, start);
        }
        if (start.isAfter(floor)) {
            floor = start;
        }
        LocalDateTime read = lastRead.get(kind);
        if (read == null) {
            return floor;
        }
        LocalDateTime overlapped = read.minusSeconds(Math.max(0, cfg.getEventOverlapSec()));
        return overlapped.isAfter(floor) ? overlapped : floor;
    }

    private static String deviceNo(SensorKind kind, Map<String, Object> row) {
        return Texts.trimToNull(row.get(kind == SensorKind.VIDEO ? "CCTV_NO" : "SENSR_NO"));
    }

    private void ingest(SensorKind kind, Map<String, Object> row, String occurredAt) {
        switch (kind) {
            case VIDEO -> {
                CctvEventRequest r = new CctvEventRequest();
                r.setPrkplceNo(Texts.trimToNull(row.get("PRKPLCE_NO")));
                r.setCctvNo(Texts.trimToNull(row.get("CCTV_NO")));
                r.setEventCd(Texts.trimToNull(row.get("EVENT_CD")));
                r.setSvrityGrad(Texts.trimToNull(row.get("SVRITY_GRAD")));
                r.setOccrDt(occurredAt);
                ingestService.ingestCctv(r);
            }
            case SOUND -> {
                SoundEventRequest r = new SoundEventRequest();
                r.setPrkplceNo(Texts.trimToNull(row.get("PRKPLCE_NO")));
                r.setSensrNo(Texts.trimToNull(row.get("SENSR_NO")));
                r.setSoundTyCd(Texts.trimToNull(row.get("SOUND_TY_CD")));
                r.setDrctCd(Texts.trimToNull(row.get("DRCT_CD")));
                r.setSmlrtRt(Texts.trimToNull(row.get("SMLRT_RT")));
                r.setOccrDt(occurredAt);
                ingestService.ingestSound(r);
            }
            case CO2 -> {
                Co2InformationRequest r = new Co2InformationRequest();
                r.setPrkplceNo(Texts.trimToNull(row.get("PRKPLCE_NO")));
                r.setSensrNo(Texts.trimToNull(row.get("SENSR_NO")));
                r.setCo2(Texts.trimToNull(row.get("CO2")));
                r.setReferenceDt(occurredAt);
                ingestService.ingestCo2(r);
            }
        }
    }
}
