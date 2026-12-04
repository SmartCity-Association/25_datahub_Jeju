package net.jwsi.datahub.situation.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.situation.dto.SituationDetail;
import net.jwsi.datahub.situation.mapper.NormEventMapper;
import net.jwsi.datahub.situation.mapper.ResponseActionMapper;
import net.jwsi.datahub.situation.mapper.RiskCalcMapper;
import net.jwsi.datahub.situation.mapper.SituationMapper;
import net.jwsi.datahub.situation.vo.CalcHistory;
import net.jwsi.datahub.situation.vo.NormEvent;
import net.jwsi.datahub.situation.vo.ResponseAction;
import net.jwsi.datahub.situation.vo.Situation;
import net.jwsi.datahub.situation.vo.SituationSearch;

@Service
@RequiredArgsConstructor
public class SituationQueryService {
    private final SituationMapper situationMapper;
    private final NormEventMapper normEventMapper;
    private final RiskCalcMapper riskCalcMapper;
    private final ResponseActionMapper responseActionMapper;

    public List<Situation> list(SituationSearch search) {
        return situationMapper.selectSituationList(search);
    }

    public long count(SituationSearch search) {
        return situationMapper.countSituationList(search);
    }

    public Situation find(String sttnId) {
        return situationMapper.selectSituation(sttnId);
    }

    public Situation get(String sttnId) {
        Situation s = find(sttnId);
        if (s == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "현장상황이 없습니다: " + sttnId);
        }
        return s;
    }

    public SituationDetail detail(String sttnId) {
        return new SituationDetail(get(sttnId), events(sttnId), calcHistory(sttnId), actions(sttnId));
    }

    public List<NormEvent> events(String sttnId) {
        return normEventMapper.selectBySituation(sttnId);
    }

    public List<CalcHistory> calcHistory(String sttnId) {
        return riskCalcMapper.selectCalcHistory(sttnId);
    }

    public List<ResponseAction> actions(String sttnId) {
        return responseActionMapper.selectActions(sttnId);
    }
}
