package net.jwsi.datahub.risk;

import static net.jwsi.datahub.risk.RiskFixtures.T0;
import static net.jwsi.datahub.risk.RiskFixtures.charger;
import static net.jwsi.datahub.risk.RiskFixtures.event;
import static net.jwsi.datahub.risk.RiskFixtures.rules12;
import static net.jwsi.datahub.risk.RiskFixtures.sound;
import static net.jwsi.datahub.risk.RiskFixtures.vurix;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import net.jwsi.datahub.risk.SituationEvaluator.Assessment;
import net.jwsi.datahub.risk.SituationEvaluator.Context;

class RuleSet12Test {
    private final SituationEvaluator evaluator = new SituationEvaluator();
    private final EventScorer scorer = new EventScorer();

    private Optional<Assessment> evaluate(boolean chargingZone, List<ChargerState> chargers, RiskEvent... events) {
        List<EventScore> scores = Arrays.stream(events).map(e -> scorer.score(e, rules12())).toList();
        return evaluator.evaluate(new Context(RiskFixtures.PARKING, RiskFixtures.ZONE, chargingZone, scores,
                chargers, T0.plusSeconds(10)), rules12());
    }

    @Test
    void singleSourceHumanEventStopsAtWarning() {
        Assessment a = evaluate(false, List.of(), vurix("FALL", T0)).orElseThrow();

        assertThat(a.code()).isEqualTo(SituationCode.HUMAN_EMERGENCY);
        assertThat(a.finalScore()).isEqualTo(79);
        assertThat(a.grade()).isEqualTo(RiskGrade.WARNING);
    }

    @Test
    void corroboratedHumanEventReachesCritical() {
        Assessment a = evaluate(false, List.of(), vurix("FALL", T0), sound("SCREAM", "0.90", T0.plusSeconds(3)))
                .orElseThrow();

        assertThat(a.finalScore()).isEqualTo(100);
        assertThat(a.grade()).isEqualTo(RiskGrade.CRITICAL);
    }

    @Test
    void singleSourceFireStaysCritical() {
        Assessment a = evaluate(false, List.of(), vurix("FIRE", T0)).orElseThrow();

        assertThat(a.code()).isEqualTo(SituationCode.FIRE_GENERAL);
        assertThat(a.grade()).isEqualTo(RiskGrade.CRITICAL);
    }

    @Test
    void otherIsCappedAtCaution() {
        Assessment a = evaluate(false, List.of(), vurix("CONGESTION", T0)).orElseThrow();

        assertThat(a.code()).isEqualTo(SituationCode.OTHER);
        assertThat(a.finalScore()).isEqualTo(59);
        assertThat(a.grade()).isEqualTo(RiskGrade.CAUTION);
    }

    @Test
    void longStopWithoutOccupancyConditionCreatesNoSituation() {
        assertThat(evaluate(true, List.of(charger("CHARGING", true)), vurix("LONG_STOP", T0))).isEmpty();
    }

    @Test
    void emergencyBellIsHumanEmergency() {
        Assessment a = evaluate(false, List.of(), vurix("EMERGENCY_BELL", T0)).orElseThrow();

        assertThat(a.code()).isEqualTo(SituationCode.HUMAN_EMERGENCY);
        assertThat(a.finalScore()).isEqualTo(70);
    }

    @Test
    void collisionInGeneralZoneIsVehicleCollision() {
        Assessment a = evaluate(false, List.of(), vurix("VEHICLE_ACCIDENT", T0)).orElseThrow();

        assertThat(a.code()).isEqualTo(SituationCode.EV_CHARGER_COLLISION);
        assertThat(a.chargeScore()).isZero();
        assertThat(a.finalScore()).isEqualTo(79);
    }

    @Test
    void silentSensorIsMonitoringGap() {
        Assessment a = evaluate(false, List.of(), event(RiskCodes.DEVICE, "NO_RESPONSE", T0).build()).orElseThrow();

        assertThat(a.code()).isEqualTo(SituationCode.MONITORING_GAP);
        assertThat(a.finalScore()).isEqualTo(50);
        assertThat(a.grade()).isEqualTo(RiskGrade.CAUTION);
        assertThat(a.crossScore()).isZero();
    }

    @Test
    void chargerFaultIsScoredAsWatch() {
        Assessment a = evaluate(true, List.of(charger("COMM_LOSS", true)),
                event(RiskCodes.EV_CHARGER, "COMM_LOSS", T0).build()).orElseThrow();

        assertThat(a.code()).isEqualTo(SituationCode.EV_CHARGER_FAULT);
        assertThat(a.finalScore()).isEqualTo(30);
        assertThat(a.grade()).isEqualTo(RiskGrade.WATCH);
    }
}
