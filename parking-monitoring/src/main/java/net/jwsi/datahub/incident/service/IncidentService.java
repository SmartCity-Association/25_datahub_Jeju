package net.jwsi.datahub.incident.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.auth.service.CurrentUser;
import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.incident.dto.IncidentAnalysis;
import net.jwsi.datahub.incident.dto.IncidentDetail;
import net.jwsi.datahub.incident.dto.IncidentTimeline;
import net.jwsi.datahub.incident.mapper.ActionResultMapper;
import net.jwsi.datahub.incident.mapper.IncidentMapper;
import net.jwsi.datahub.incident.mapper.ProcessHistoryMapper;
import net.jwsi.datahub.incident.vo.ActionResult;
import net.jwsi.datahub.incident.vo.FinalEvent;
import net.jwsi.datahub.incident.vo.IncidentSearch;
import net.jwsi.datahub.incident.vo.ProcessHistory;
import net.jwsi.datahub.ingest.service.RawEventService;
import net.jwsi.datahub.master.service.ChargerService;
import net.jwsi.datahub.situation.service.SituationQueryService;
import net.jwsi.datahub.sop.service.SopService;
import net.jwsi.datahub.sop.vo.Sop;

@Slf4j
@Service
@RequiredArgsConstructor
public class IncidentService {
    private final IncidentMapper incidentMapper;
    private final ProcessHistoryMapper processHistoryMapper;
    private final ActionResultMapper actionResultMapper;
    private final SituationQueryService situationQueryService;
    private final RawEventService rawEventService;
    private final ChargerService chargerService;
    private final SopService sopService;
    private final CurrentUser currentUser;

    public List<FinalEvent> list(IncidentSearch search) {
        return incidentMapper.selectList(search);
    }

    public long count(IncidentSearch search) {
        return incidentMapper.countList(search);
    }

    public List<Map<String, Object>> countByStatus(IncidentSearch search) {
        search.setIgnoreStatus(true);
        return incidentMapper.countByStatus(search);
    }

    public List<FinalEvent> pending(int limit) {
        return incidentMapper.selectPending(limit);
    }

    public FinalEvent get(Long fnlevtNo) {
        FinalEvent event = incidentMapper.selectFinalEvent(fnlevtNo);
        if (event == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "최종 이벤트가 없습니다: " + fnlevtNo);
        }
        return event;
    }

    public IncidentDetail detail(Long fnlevtNo) {
        FinalEvent event = get(fnlevtNo);
        String sttnId = event.getSttnId();
        Sop sop = sopService.checklistForEvent(event);
        List<ProcessHistory> history = processHistoryMapper.selectHistory(fnlevtNo);
        return new IncidentDetail(event, situationQueryService.find(sttnId), situationQueryService.events(sttnId),
                rawEventService.bySituation(sttnId),
                IncidentAnalysis.of(event, situationQueryService.calcHistory(sttnId)),
                situationQueryService.actions(sttnId), chargerService.abnormalInZone(event.getZoneId()), sop,
                sop == null ? 0 : sop.countRemainingEssential(), history,
                actionResultMapper.selectActionResults(fnlevtNo),
                IncidentStatusService.nextStatuses(event.getPrcsSttsCd()), IncidentTimeline.of(event, history, sop));
    }

    @Transactional
    public List<ActionResult> saveActionResult(ActionResult result) {
        FinalEvent event = get(result.getFnlevtNo());
        result.setRgtrId(currentUser.id());
        result.setRegDt(null);
        actionResultMapper.insertActionResult(result);
        log.info("조치 결과 등록 #{} ({})", event.getFnlevtNo(), result.getRgtrId());
        return actionResultMapper.selectActionResults(result.getFnlevtNo());
    }
}
