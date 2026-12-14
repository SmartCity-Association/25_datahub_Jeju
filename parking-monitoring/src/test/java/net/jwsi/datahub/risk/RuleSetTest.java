package net.jwsi.datahub.risk;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class RuleSetTest {

    @Test
    void parsesSampleRuleVersion() {
        RuleSet rules = RiskFixtures.rules();

        assertThat(rules.baseScores()).hasSize(23);
        assertThat(rules.baseScore("VURIX", "FIRE")).isEqualTo(100);
        assertThat(rules.baseScore("SOUND", "HORN")).isEqualTo(35);
        assertThat(rules.co2Bands()).hasSize(6);
        assertThat(rules.similarityFactors()).hasSize(5);
        assertThat(rules.qualityFactors()).containsKeys(RiskCodes.GOOD, RiskCodes.DEGRADED, RiskCodes.UNKNOWN);
        assertThat(rules.caps()).containsEntry("VENTILATION", 79).containsEntry("MONITORING_GAP", 59);
        assertThat(rules.lowSimilarityCap()).isEqualTo(39);
        assertThat(rules.floors()).hasSize(3);
        assertThat(rules.grades()).hasSize(5);
        assertThat(rules.chargeContextBonus()).isEqualTo(5);
        assertThat(rules.windowsSec()).containsEntry("fire", 60).containsEntry("co2", 300);
        assertThat(rules.defaults().occupancyGraceMin()).isEqualTo(30);
    }

    @Test
    void bandLookupUsesNearestLowerBound() {
        RuleSet rules = RiskFixtures.rules();

        assertThat(RuleSet.lookup(rules.trendBonus(), new BigDecimal("29.5"), 0)).isZero();
        assertThat(RuleSet.lookup(rules.trendBonus(), new BigDecimal("30"), 0)).isEqualTo(5);
        assertThat(RuleSet.lookup(rules.similarityFactors(), new BigDecimal("0.8999")))
                .isEqualByComparingTo("0.9");
        assertThat(RuleSet.lookup(rules.similarityFactors(), new BigDecimal("0.42"))).isEqualByComparingTo("0.4");
        assertThat(RuleSet.lookup(rules.grades(), BigDecimal.valueOf(79))).isEqualTo(RiskGrade.WARNING);
        assertThat(RuleSet.lookup(rules.grades(), BigDecimal.valueOf(80))).isEqualTo(RiskGrade.CRITICAL);
    }

    @Test
    void situationConditionsCanBeOverridden() {
        String json = """
                {"ruleTemplates": [], "situationConditions": {
                  "groups": {"VURIX_FIRE": ["FIRE", "SMOKE", "FLAME"]},
                  "thresholds": {"OTHER_MIN_SCORE": 60}}}
                """;
        RuleSet rules = RuleSet.parse("TEST", json);

        assertThat(rules.conditions().in("VURIX_FIRE", "FLAME")).isTrue();
        assertThat(rules.conditions().threshold("OTHER_MIN_SCORE")).isEqualByComparingTo("60");
        assertThat(rules.conditions().threshold("Z_HIGH")).isEqualByComparingTo("0.85");
    }
}
