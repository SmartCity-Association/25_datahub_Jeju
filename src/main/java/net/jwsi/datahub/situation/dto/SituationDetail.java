package net.jwsi.datahub.situation.dto;

import java.util.List;

import net.jwsi.datahub.situation.vo.CalcHistory;
import net.jwsi.datahub.situation.vo.NormEvent;
import net.jwsi.datahub.situation.vo.ResponseAction;
import net.jwsi.datahub.situation.vo.Situation;

public record SituationDetail(Situation situation, List<NormEvent> events, List<CalcHistory> calcHistory,
        List<ResponseAction> actions) {
}
