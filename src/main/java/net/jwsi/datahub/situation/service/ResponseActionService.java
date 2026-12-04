package net.jwsi.datahub.situation.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.common.util.Ids;
import net.jwsi.datahub.risk.RiskGrade;
import net.jwsi.datahub.situation.mapper.ResponseActionMapper;
import net.jwsi.datahub.situation.vo.ResponseAction;

@Service
@RequiredArgsConstructor
public class ResponseActionService {
    private static final String TARGET = "관제요원";

    private final ResponseActionMapper responseActionMapper;

    public void request(String sttnId, RiskGrade grade, LocalDateTime at) {
        ResponseAction action = new ResponseAction();
        action.setCrspActnId(Ids.next("ACT"));
        action.setSttnId(sttnId);
        action.setActnTypeCd(actionType(grade));
        action.setActnSttsCd(Codes.ACTN_REQUESTED);
        action.setActnTrgt(TARGET);
        action.setDmndDt(at);
        action.setActnOpnn(grade.label() + " 등급 대응 요청");
        responseActionMapper.insertAction(action);
    }

    public void acknowledge(String sttnId, LocalDateTime at, String operatorId, String opinion) {
        responseActionMapper.acknowledgeActions(sttnId, at, operatorId, opinion);
    }

    public void finish(String sttnId, String status, LocalDateTime at, String operatorId, String opinion) {
        responseActionMapper.finishActions(sttnId, status, at, operatorId, opinion);
    }

    private static String actionType(RiskGrade grade) {
        return switch (grade) {
            case CAUTION -> "POPUP";
            case WARNING -> "NOTIFY";
            case CRITICAL -> "ALARM";
            default -> "REVIEW";
        };
    }
}
