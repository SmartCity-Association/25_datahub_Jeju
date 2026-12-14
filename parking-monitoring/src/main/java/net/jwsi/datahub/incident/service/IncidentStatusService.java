package net.jwsi.datahub.incident.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.auth.service.CurrentUser;
import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.common.lock.ZoneLocks;
import net.jwsi.datahub.incident.dto.IncidentDetail;
import net.jwsi.datahub.incident.dto.IncidentNotice;
import net.jwsi.datahub.incident.mapper.IncidentMapper;
import net.jwsi.datahub.incident.mapper.ProcessHistoryMapper;
import net.jwsi.datahub.incident.vo.FinalEvent;
import net.jwsi.datahub.incident.vo.ProcessHistory;
import net.jwsi.datahub.situation.service.SituationStatusService;
import net.jwsi.datahub.sop.service.SopService;

@Slf4j
@Service
@RequiredArgsConstructor
public class IncidentStatusService {
    private final IncidentService incidentService;
    private final IncidentMapper incidentMapper;
    private final ProcessHistoryMapper processHistoryMapper;
    private final SituationStatusService situationStatusService;
    private final SopService sopService;
    private final CurrentUser currentUser;
    private final ZoneLocks zoneLocks;
    private final TransactionTemplate tx;
    private final ApplicationEventPublisher events;

    public static List<String> nextStatuses(String current) {
        return switch (current) {
            case Codes.PRCS_RECEIPT -> List.of(Codes.PRCS_IN_PROGRESS, Codes.PRCS_FALSE_ALARM);
            case Codes.PRCS_IN_PROGRESS -> List.of(Codes.PRCS_DONE, Codes.PRCS_FALSE_ALARM);
            default -> List.of();
        };
    }

    public IncidentDetail change(Long fnlevtNo, String toCd, String memo) {
        String zoneId = incidentService.get(fnlevtNo).getZoneId();
        return zoneLocks.run(zoneId, () -> tx.execute(status -> apply(fnlevtNo, toCd, memo)));
    }

    private IncidentDetail apply(Long fnlevtNo, String toCd, String memo) {
        FinalEvent event = incidentService.get(fnlevtNo);
        String from = event.getPrcsSttsCd();
        if (!nextStatuses(from).contains(toCd)) {
            throw new ApiException(HttpStatus.CONFLICT, String.format("처리상태 변경 불가 (%s -> %s)", Codes.statusName(from),
                    Codes.statusName(toCd)));
        }
        if (Codes.PRCS_DONE.equals(toCd)) {
            long remaining = sopService.remainingEssentialCount(event);
            if (remaining > 0) {
                throw new ApiException(HttpStatus.CONFLICT, "필수 SOP 항목 " + remaining + "건 미수행");
            }
        }
        LocalDateTime now = LocalDateTime.now();
        String operator = currentUser.id();
        ProcessHistory history = new ProcessHistory();
        history.setFnlevtNo(fnlevtNo);
        history.setBfrPrcsSttsCd(from);
        history.setChgPrcsSttsCd(toCd);
        history.setPrcrId(operator);
        history.setPrcsDt(now);
        history.setPrcsMemo(memo);
        processHistoryMapper.insertHistory(history);
        boolean closing = Codes.PRCS_DONE.equals(toCd) || Codes.PRCS_FALSE_ALARM.equals(toCd);
        incidentMapper.updateStatus(fnlevtNo, toCd, closing ? now : null, operator);
        followSituation(event.getSttnId(), toCd, memo, operator, now);
        if (closing) {
            events.publishEvent(IncidentNotice.released(fnlevtNo));
        }
        log.info("처리상태 변경 #{} {} -> {} ({})", fnlevtNo, Codes.statusName(from), Codes.statusName(toCd), operator);
        return incidentService.detail(fnlevtNo);
    }

    private void followSituation(String sttnId, String prcsSttsCd, String memo, String operator, LocalDateTime now) {
        switch (prcsSttsCd) {
            case Codes.PRCS_IN_PROGRESS -> situationStatusService.acknowledge(sttnId, now, operator, memo);
            case Codes.PRCS_DONE -> situationStatusService.resolve(sttnId, now, operator, memo);
            case Codes.PRCS_FALSE_ALARM -> situationStatusService.dismiss(sttnId, now, operator, memo);
            default -> {
            }
        }
    }
}
