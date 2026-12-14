package net.jwsi.datahub.sop.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.auth.service.CurrentUser;
import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.common.lock.ZoneLocks;
import net.jwsi.datahub.incident.mapper.IncidentMapper;
import net.jwsi.datahub.incident.vo.FinalEvent;
import net.jwsi.datahub.sop.dto.SopFulfillRequest;
import net.jwsi.datahub.sop.mapper.SopChecklistMapper;
import net.jwsi.datahub.sop.mapper.SopMapper;
import net.jwsi.datahub.sop.vo.Sop;
import net.jwsi.datahub.sop.vo.SopChecklistItem;

@Slf4j
@Service
@RequiredArgsConstructor
public class SopService {
    private final SopMapper sopMapper;
    private final SopChecklistMapper checklistMapper;
    private final IncidentMapper incidentMapper;
    private final CurrentUser currentUser;
    private final ZoneLocks zoneLocks;
    private final TransactionTemplate tx;

    public Sop resolve(String sttnCd, String riskLvlCd) {
        String today = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        Sop sop = sopMapper.selectMappedSop(sttnCd, riskLvlCd, today);
        return sop != null ? sop : sopMapper.selectFallbackSop(sttnCd, riskLvlCd, today);
    }

    public Sop checklistForEvent(FinalEvent event) {
        Sop sop = resolve(event.getSttnCd(), event.getRiskLvlCd());
        if (sop != null) {
            sop.setItems(checklistMapper.selectChecklistForEvent(sop.getSopMngNo(), event.getFnlevtNo()));
        }
        return sop;
    }

    public Sop checklistForIncident(Long fnlevtNo) {
        return checklistForEvent(incident(fnlevtNo));
    }

    public long remainingEssentialCount(FinalEvent event) {
        Sop sop = checklistForEvent(event);
        return sop == null ? 0 : sop.countRemainingEssential();
    }

    public Sop fulfill(SopFulfillRequest request) {
        String zoneId = incident(request.getFnlevtNo()).getZoneId();
        return zoneLocks.run(zoneId, () -> tx.execute(status -> applyFulfill(request)));
    }

    private Sop applyFulfill(SopFulfillRequest request) {
        FinalEvent event = incident(request.getFnlevtNo());
        if (!Codes.isOpenIncident(event.getPrcsSttsCd())) {
            throw new ApiException(HttpStatus.CONFLICT, "종결된 이벤트는 SOP를 수행할 수 없습니다.");
        }
        SopChecklistItem item = checklistMapper.selectChecklistItem(request.getChklstNo());
        if (item == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "체크리스트 항목이 없습니다: " + request.getChklstNo());
        }
        Sop sop = resolve(event.getSttnCd(), event.getRiskLvlCd());
        if (sop == null || !sop.getSopMngNo().equals(item.getSopMngNo())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "이 사건에 적용된 SOP의 항목이 아닙니다: " + request.getChklstNo());
        }
        if (!"Y".equals(item.getUseYn())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "사용하지 않는 체크리스트 항목입니다: " + request.getChklstNo());
        }
        String operator = currentUser.id();
        checklistMapper.insertFulfill(event.getFnlevtNo(), item.getChklstNo(), request.getFlfmtYn(),
                request.getFlfmtMemo(), LocalDateTime.now(), operator);
        log.info("SOP 항목 {} #{} - {}. {} ({})", "Y".equals(request.getFlfmtYn()) ? "수행" : "수행 취소",
                event.getFnlevtNo(), item.getStepSn(), item.getArtclCn(), operator);
        return checklistForEvent(event);
    }

    private FinalEvent incident(Long fnlevtNo) {
        FinalEvent event = incidentMapper.selectFinalEvent(fnlevtNo);
        if (event == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "최종 이벤트가 없습니다: " + fnlevtNo);
        }
        return event;
    }
}
