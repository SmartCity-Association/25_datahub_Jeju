package net.jwsi.datahub.risk;

import static net.jwsi.datahub.risk.RiskFixtures.T0;
import static net.jwsi.datahub.risk.RiskFixtures.co2;
import static net.jwsi.datahub.risk.RiskFixtures.event;
import static net.jwsi.datahub.risk.RiskFixtures.score;
import static net.jwsi.datahub.risk.RiskFixtures.sound;
import static net.jwsi.datahub.risk.RiskFixtures.vurix;
import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class EventScorerTest {

    @Test
    void co2ScoreAddsTrendAndRepeatBonus() {
        RiskEvent e = co2("2300", "2170", 60, T0).toBuilder().repeatCount(2).build();

        EventScore s = score(e);

        assertThat(s.baseScore()).isEqualTo(75);
        assertThat(s.riseRate()).isEqualByComparingTo("130");
        assertThat(s.trendBonus()).isEqualTo(15);
        assertThat(s.repeatBonus()).isEqualTo(2);
        assertThat(s.score()).isEqualTo(92);
    }

    @Test
    void soundScoreAppliesSimilarityFactor() {
        assertThat(score(sound("EXPLOSION", "0.89", T0)).score()).isEqualTo(90);
        assertThat(score(sound("EXPLOSION", "0.42", T0)).score()).isEqualTo(40);
    }

    @Test
    void halfIsRoundedUp() {
        EventScore s = score(sound("VEHICLE_COLLISION", "0.87", T0));

        assertThat(s.qualityFactor()).isEqualByComparingTo("0.90");
        assertThat(s.score()).isEqualTo(77);
    }

    @Test
    void soundQualityMultipliesGeneralAndSimilarityFactors() {
        RiskEvent e = sound("EXPLOSION", "0.87", T0).toBuilder().qualityStatus(RiskCodes.DEGRADED).build();

        EventScore s = score(e);

        assertThat(s.qualityFactor()).isEqualByComparingTo("0.72");
        assertThat(s.score()).isEqualTo(72);
    }

    @Test
    void soundWithoutSimilarityIsTreatedAsUnknownQuality() {
        EventScore s = score(sound("EXPLOSION", null, T0));

        assertThat(s.qualityFactor()).isEqualByComparingTo("0.6");
        assertThat(s.score()).isEqualTo(60);
    }

    @Test
    void invalidEventIsExcluded() {
        RiskEvent e = vurix("FIRE", T0).toBuilder().qualityStatus(RiskCodes.INVALID).build();

        assertThat(score(e).status()).isEqualTo(EventScore.Status.EXCLUDED);
        assertThat(score(vurix("FIRE", null)).status()).isEqualTo(EventScore.Status.EXCLUDED);
    }

    @Test
    void unknownEventCodeWaitsForScoreRule() {
        EventScore s = score(vurix("NEW_DETECTION", T0));

        assertThat(s.status()).isEqualTo(EventScore.Status.PENDING_SCORE_RULE);
        assertThat(s.score()).isNull();
    }

    @Test
    void co2TrendIgnoredWhenSampleGapTooLongOrFalling() {
        EventScore stale = score(co2("2300", "2170", 900, T0));
        EventScore falling = score(co2("2300", "2400", 60, T0));

        assertThat(stale.riseRate()).isNull();
        assertThat(stale.score()).isEqualTo(75);
        assertThat(falling.riseRate()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(falling.score()).isEqualTo(75);
    }

    @Test
    void chargerStatusEventHasNoScoreYet() {
        EventScore s = score(event(RiskCodes.EV_CHARGER, "COMM_LOSS", T0).build());

        assertThat(s.status()).isEqualTo(EventScore.Status.PENDING_SCORE_RULE);
    }
}
