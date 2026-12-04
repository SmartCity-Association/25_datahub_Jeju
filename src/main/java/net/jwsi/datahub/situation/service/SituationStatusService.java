package net.jwsi.datahub.situation.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.situation.mapper.SituationMapper;

@Service
@RequiredArgsConstructor
public class SituationStatusService {
    private final SituationMapper situationMapper;
    private final ResponseActionService responseActionService;

    public void acknowledge(String sttnId, LocalDateTime at, String operatorId, String memo) {
        situationMapper.updateSituationStatus(sttnId, Codes.STTN_ACKNOWLEDGED, null);
        responseActionService.acknowledge(sttnId, at, operatorId, memo);
    }

    public void resolve(String sttnId, LocalDateTime at, String operatorId, String memo) {
        situationMapper.updateSituationStatus(sttnId, Codes.STTN_RESOLVED, at);
        responseActionService.finish(sttnId, Codes.ACTN_DONE, at, operatorId, memo);
    }

    public void dismiss(String sttnId, LocalDateTime at, String operatorId, String memo) {
        situationMapper.updateSituationStatus(sttnId, Codes.STTN_CLOSED, at);
        responseActionService.finish(sttnId, Codes.ACTN_CANCELLED, at, operatorId, memo);
    }
}
