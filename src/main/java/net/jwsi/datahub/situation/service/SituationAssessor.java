package net.jwsi.datahub.situation.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.master.service.ChargerService;
import net.jwsi.datahub.master.vo.Charger;
import net.jwsi.datahub.master.vo.ParkingZone;
import net.jwsi.datahub.risk.ChargerState;
import net.jwsi.datahub.risk.EventScore;
import net.jwsi.datahub.risk.EventScorer;
import net.jwsi.datahub.risk.RiskCodeMapper;
import net.jwsi.datahub.risk.RuleSet;
import net.jwsi.datahub.risk.SituationEvaluator;
import net.jwsi.datahub.risk.SituationEvaluator.Assessment;
import net.jwsi.datahub.situation.vo.NormEvent;

@Component
@RequiredArgsConstructor
class SituationAssessor {
    private final EventScorer scorer;
    private final SituationEvaluator evaluator;
    private final RiskCodeMapper codeMapper;
    private final ChargerService chargerService;
    private final DatahubProperties properties;

    Evaluation evaluate(List<NormEvent> members, NormEvent trigger, RuleSet rules, ParkingZone zone) {
        Map<String, NormEvent> byId = new HashMap<>();
        List<EventScore> scores = new ArrayList<>();
        for (NormEvent m : members) {
            byId.put(String.valueOf(m.getEvtId()), m);
            scores.add(scorer.score(m.toRiskEvent(), rules));
        }
        LocalDateTime at = members.stream().map(NormEvent::getEvtOcrnDt).filter(Objects::nonNull)
                .max(Comparator.naturalOrder()).orElse(trigger.getEvtOcrnDt());
        SituationEvaluator.Context context = new SituationEvaluator.Context(trigger.getPrkMngId(),
                trigger.getZoneId(), zone != null && zone.charging(), scores, chargers(trigger.getZoneId(), at), at);
        Assessment assessment = evaluator.evaluate(context, rules).filter(a -> a.representative() != null)
                .orElse(null);
        return new Evaluation(assessment, byId);
    }

    private List<ChargerState> chargers(String zoneId, LocalDateTime at) {
        int maxAgeMin = properties.getRisk().getChargerStatusMaxAgeMin();
        return chargerService.inZone(zoneId).stream()
                .map(c -> toState(c, zoneId, at, maxAgeMin)).toList();
    }

    private ChargerState toState(Charger c, String zoneId, LocalDateTime at, int maxAgeMin) {
        String status = codeMapper.chargerStatus(c.getChgrSttsCd());
        LocalDateTime confirmedAt = c.getSyncDt() != null ? c.getSyncDt() : c.getSttsUpdDt();
        ZoneId zone = ZoneId.of("Asia/Seoul");
        boolean fresh = confirmedAt != null && at != null
                && Math.abs(Duration.between(confirmedAt.atZone(zone), at.atZone(zone)).toMinutes()) <= maxAgeMin;
        return new ChargerState(c.getLastSttsNo() == null ? null : String.valueOf(c.getLastSttsNo()),
                c.getChgrMngNo(), zoneId, status, fresh && !RiskCodeMapper.UNKNOWN.equals(status),
                c.getSttsUpdDt(), c.getLastChrgEndDt());
    }
}
