package net.jwsi.datahub.risk;

import static net.jwsi.datahub.risk.RiskFixtures.T0;
import static net.jwsi.datahub.risk.RiskFixtures.charger;
import static net.jwsi.datahub.risk.RiskFixtures.co2;
import static net.jwsi.datahub.risk.RiskFixtures.context;
import static net.jwsi.datahub.risk.RiskFixtures.event;
import static net.jwsi.datahub.risk.RiskFixtures.rules;
import static net.jwsi.datahub.risk.RiskFixtures.sound;
import static net.jwsi.datahub.risk.RiskFixtures.vurix;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import net.jwsi.datahub.risk.SituationEvaluator.Assessment;
import net.jwsi.datahub.risk.SituationEvaluator.CalcStatus;
import net.jwsi.datahub.risk.SituationEvaluator.Context;

class SituationEvaluatorTest {
    private final SituationEvaluator evaluator = new SituationEvaluator();

    private Assessment assess(Context ctx) {
        Optional<Assessment> result = evaluator.evaluate(ctx, rules());
        assertThat(result).isPresent();
        return result.get();
    }

    @Test
    void definitionExample81ChargingFireIsCritical() {
        RiskEvent fire = vurix("FIRE", T0);
        Assessment a = assess(context(true, List.of(charger("CHARGING", true)),
                fire, sound("EXPLOSION", "0.89", T0.plusSeconds(10)), co2("2450", "2320", 60, T0.plusSeconds(20))));

        assertThat(a.code()).isEqualTo(SituationCode.EV_FIRE_RUNAWAY);
        assertThat(a.baseScore()).isEqualTo(100);
        assertThat(a.crossScore()).isEqualTo(20);
        assertThat(a.chargeScore()).isEqualTo(5);
        assertThat(a.sum()).isEqualTo(125);
        assertThat(a.finalScore()).isEqualTo(100);
        assertThat(a.grade()).isEqualTo(RiskGrade.CRITICAL);
        assertThat(a.representative().event()).isEqualTo(fire);
    }

    @Test
    void definitionExample82VentilationIsCappedWithoutFireEvidence() {
        Assessment a = assess(context(true, List.of(charger("AVAILABLE", true)),
                co2("2300", "2170", 60, T0).toBuilder().repeatCount(2).build(),
                vurix("CONGESTION", T0.plusSeconds(30))));

        assertThat(a.code()).isEqualTo(SituationCode.VENTILATION);
        assertThat(a.baseScore()).isEqualTo(92);
        assertThat(a.crossScore()).isEqualTo(10);
        assertThat(a.chargeScore()).isZero();
        assertThat(a.sum()).isEqualTo(102);
        assertThat(a.limited()).isEqualTo(100);
        assertThat(a.cap()).isEqualTo(79);
        assertThat(a.finalScore()).isEqualTo(79);
        assertThat(a.grade()).isEqualTo(RiskGrade.WARNING);
    }

    @Test
    void definitionExample83ChargerCollisionWithCommLoss() {
        Assessment a = assess(context(true, List.of(charger("COMM_LOSS", true)),
                vurix("VEHICLE_ACCIDENT", T0), sound("VEHICLE_COLLISION", "0.87", T0.plusSeconds(5))));

        assertThat(a.code()).isEqualTo(SituationCode.EV_CHARGER_COLLISION);
        assertThat(a.baseScore()).isEqualTo(90);
        assertThat(a.crossScore()).isEqualTo(10);
        assertThat(a.chargeScore()).isZero();
        assertThat(a.finalScore()).isEqualTo(100);
        assertThat(a.grade()).isEqualTo(RiskGrade.CRITICAL);
    }

    @Test
    void definitionExample84LowSimilarityExplosionIsOther() {
        Assessment a = assess(context(false, List.of(), sound("EXPLOSION", "0.42", T0)));

        assertThat(a.code()).isEqualTo(SituationCode.OTHER);
        assertThat(a.baseScore()).isEqualTo(40);
        assertThat(a.cap()).isEqualTo(39);
        assertThat(a.finalScore()).isEqualTo(39);
        assertThat(a.grade()).isEqualTo(RiskGrade.WATCH);
    }

    @Test
    void sampleFireWithInvalidChargerIsGeneralFire() {
        Assessment a = assess(context(true, List.of(charger("UNRECOGNIZED", false)), vurix("FIRE", T0)));

        assertThat(a.code()).isEqualTo(SituationCode.FIRE_GENERAL);
        assertThat(a.chargeScore()).isZero();
        assertThat(a.floor()).isEqualTo(80);
        assertThat(a.finalScore()).isEqualTo(100);
        assertThat(a.grade()).isEqualTo(RiskGrade.CRITICAL);
        assertThat(a.reasons()).anyMatch(r -> r.contains("일반 화재"));
    }

    @Test
    void sampleAccidentWhileChargingGetsChargeBonus() {
        Assessment a = assess(context(true, List.of(charger("CHARGING", true)), vurix("VEHICLE_ACCIDENT", T0)));

        assertThat(a.code()).isEqualTo(SituationCode.EV_CHARGER_COLLISION);
        assertThat(a.crossScore()).isZero();
        assertThat(a.chargeScore()).isEqualTo(5);
        assertThat(a.finalScore()).isEqualTo(95);
        assertThat(a.charger()).isNotNull();
    }

    @Test
    void sampleOccupancyAfterChargeEnded() {
        Assessment a = assess(context(true, List.of(charger("AVAILABLE", true, T0.minusMinutes(40))),
                vurix("PARKING", T0)));

        assertThat(a.code()).isEqualTo(SituationCode.EV_OCCUPANCY);
        assertThat(a.baseScore()).isEqualTo(20);
        assertThat(a.cap()).isEqualTo(39);
        assertThat(a.finalScore()).isEqualTo(20);
        assertThat(a.grade()).isEqualTo(RiskGrade.WATCH);
    }

    @Test
    void occupancyWithinGraceCreatesNoSituation() {
        Context ctx = context(true, List.of(charger("AVAILABLE", true, T0.minusMinutes(20))), vurix("PARKING", T0));

        assertThat(evaluator.evaluate(ctx, rules())).isEmpty();
    }

    @Test
    void routineMotionCreatesNoSituation() {
        assertThat(evaluator.evaluate(context(false, List.of(), vurix("MOTION", T0)), rules())).isEmpty();
    }

    @Test
    void chargerFaultWaitsForScoreRule() {
        Assessment a = assess(context(true, List.of(charger("COMM_LOSS", true)),
                event(RiskCodes.EV_CHARGER, "COMM_LOSS", T0).build()));

        assertThat(a.code()).isEqualTo(SituationCode.EV_CHARGER_FAULT);
        assertThat(a.calcStatus()).isEqualTo(CalcStatus.PENDING_SCORE_RULE);
        assertThat(a.finalScore()).isNull();
        assertThat(a.grade()).isNull();
    }

    @Test
    void chargerFaultStateAloneDoesNotHideMonitoringGap() {
        Assessment a = assess(context(true, List.of(charger("COMM_LOSS", true)), vurix("CAMERA_DISCONNECTED", T0)));

        assertThat(a.code()).isEqualTo(SituationCode.MONITORING_GAP);
        assertThat(a.grade()).isEqualTo(RiskGrade.CAUTION);
    }

    @Test
    void outOfRangeSimilarityNeverTriggersFireOrFloor() {
        Assessment a = assess(context(false, List.of(), sound("EXPLOSION", "1.5", T0)));

        assertThat(a.code()).isNotEqualTo(SituationCode.FIRE_GENERAL);
        assertThat(a.floor()).isNull();
    }

    @Test
    void fireCodesBelongToSameIncident() {
        assertThat(SituationCode.FIRE_GENERAL.sameIncident(SituationCode.EV_FIRE_RUNAWAY)).isTrue();
        assertThat(SituationCode.HUMAN_EMERGENCY.sameIncident(SituationCode.HUMAN_EMERGENCY)).isTrue();
        assertThat(SituationCode.FIRE_GENERAL.sameIncident(SituationCode.MONITORING_GAP)).isFalse();
        assertThat(SituationCode.OTHER.code()).isEqualTo("10");
    }

    @Test
    void ventilationFromTwoConsecutiveRises() {
        Assessment a = assess(context(false, List.of(),
                co2("1200", "1160", 60, T0), co2("1240", "1200", 60, T0.plusSeconds(60))));

        assertThat(a.code()).isEqualTo(SituationCode.VENTILATION);
        assertThat(a.baseScore()).isEqualTo(35);
        assertThat(a.grade()).isEqualTo(RiskGrade.WATCH);
    }

    @Test
    void safetyFloorRaisesStructuredCall() {
        RiskEvent call = sound("STRUCTURED_CALL", "0.86", T0).toBuilder().qualityStatus(RiskCodes.DEGRADED).build();

        Assessment a = assess(context(false, List.of(), call));

        assertThat(a.code()).isEqualTo(SituationCode.HUMAN_EMERGENCY);
        assertThat(a.baseScore()).isEqualTo(68);
        assertThat(a.floor()).isEqualTo(80);
        assertThat(a.finalScore()).isEqualTo(80);
        assertThat(a.grade()).isEqualTo(RiskGrade.CRITICAL);
    }

    @Test
    void unrelatedEventIsKeptAsUnlinkedEvidence() {
        RiskEvent motion = vurix("MOTION", T0.plusSeconds(3));
        Assessment a = assess(context(false, List.of(), vurix("FIRE", T0), motion));

        assertThat(a.code()).isEqualTo(SituationCode.FIRE_GENERAL);
        assertThat(a.crossScore()).isZero();
        assertThat(a.evidence()).anySatisfy(ev -> {
            assertThat(ev.score().event()).isEqualTo(motion);
            assertThat(ev.linked()).isFalse();
        });
    }

    @Test
    void explanationKeepsReproducibleNumbers() {
        Assessment a = assess(context(true, List.of(charger("AVAILABLE", true)),
                co2("2300", "2170", 60, T0).toBuilder().repeatCount(2).build(), vurix("CONGESTION", T0)));

        assertThat(a.explanation()).containsEntry("B", 92).containsEntry("X", 10).containsEntry("sum", 102)
                .containsEntry("clamp", 100).containsEntry("cap", 79).containsEntry("final", 79)
                .containsEntry("ruleVersion", "RB-1.1");
    }
}
