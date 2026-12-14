package net.jwsi.datahub.incident.dto;

import java.util.List;

import net.jwsi.datahub.incident.vo.ActionResult;
import net.jwsi.datahub.incident.vo.FinalEvent;
import net.jwsi.datahub.incident.vo.ProcessHistory;
import net.jwsi.datahub.ingest.vo.RawEvent;
import net.jwsi.datahub.master.vo.Charger;
import net.jwsi.datahub.situation.vo.NormEvent;
import net.jwsi.datahub.situation.vo.ResponseAction;
import net.jwsi.datahub.situation.vo.Situation;
import net.jwsi.datahub.sop.vo.Sop;

public record IncidentDetail(FinalEvent event, Situation situation, List<NormEvent> normEvents,
        List<RawEvent> rawEvents, IncidentAnalysis analysis, List<ResponseAction> actions,
        List<Charger> chargerRefs, Sop sop, long remainingEssential, List<ProcessHistory> history,
        List<ActionResult> actionResults, List<String> nextStatuses, IncidentTimeline timeline) {
}
