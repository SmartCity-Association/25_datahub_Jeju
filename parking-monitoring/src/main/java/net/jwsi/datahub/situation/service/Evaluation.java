package net.jwsi.datahub.situation.service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import net.jwsi.datahub.risk.SituationEvaluator.Assessment;
import net.jwsi.datahub.risk.SituationEvaluator.Evidence;
import net.jwsi.datahub.situation.vo.NormEvent;

record Evaluation(Assessment assessment, Map<String, NormEvent> members) {

    boolean found() {
        return assessment != null;
    }

    NormEvent member(Evidence evidence) {
        return members.get(evidence.score().event().eventId());
    }

    NormEvent representative() {
        return members.get(assessment.representative().event().eventId());
    }

    List<NormEvent> linked() {
        return assessment.evidence().stream().filter(Evidence::linked).map(this::member).filter(Objects::nonNull)
                .toList();
    }

    boolean links(NormEvent event) {
        String eventId = String.valueOf(event.getEvtId());
        return found() && assessment.evidence().stream()
                .anyMatch(e -> e.linked() && eventId.equals(e.score().event().eventId()));
    }
}
