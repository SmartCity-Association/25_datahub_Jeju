package net.jwsi.datahub.risk;

import static net.jwsi.datahub.risk.RiskFixtures.PARKING;
import static net.jwsi.datahub.risk.RiskFixtures.T0;
import static net.jwsi.datahub.risk.RiskFixtures.ZONE;
import static net.jwsi.datahub.risk.RiskFixtures.co2;
import static net.jwsi.datahub.risk.RiskFixtures.rules;
import static net.jwsi.datahub.risk.RiskFixtures.vurix;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import net.jwsi.datahub.risk.SituationJoinPolicy.OpenSituation;

class SituationJoinPolicyTest {
    private final SituationJoinPolicy policy = new SituationJoinPolicy();

    private OpenSituation fire(String status) {
        return new OpenSituation("STTN-1", PARKING, ZONE, SituationCode.FIRE_GENERAL, status, T0,
                T0.plusSeconds(50));
    }

    @Test
    void windowSlidesFromLastEvent() {
        assertThat(policy.canJoin(fire("OPEN"), vurix("FIRE", T0.plusSeconds(115)), rules())).isTrue();
        assertThat(policy.canJoin(fire("OPEN"), vurix("FIRE", T0.plusSeconds(120)), rules())).isFalse();
    }

    @Test
    void slowerSourceUsesItsOwnWindow() {
        assertThat(policy.canJoin(fire("OPEN"), co2("2400", "2300", 60, T0.plusSeconds(290)), rules())).isTrue();
    }

    @Test
    void lateEventWithinReevaluationLimitJoins() {
        assertThat(policy.canJoin(fire("UPDATED"), vurix("FIRE", T0.minusMinutes(4)), rules())).isTrue();
        assertThat(policy.canJoin(fire("UPDATED"), vurix("FIRE", T0.minusMinutes(6)), rules())).isFalse();
    }

    @Test
    void closedSituationOrOtherZoneDoesNotJoin() {
        assertThat(policy.canJoin(fire(RiskCodes.RESOLVED), vurix("FIRE", T0.plusSeconds(10)), rules())).isFalse();
        RiskEvent otherZone = vurix("FIRE", T0.plusSeconds(10)).toBuilder().zoneId("ZONE-02").build();
        assertThat(policy.canJoin(fire("OPEN"), otherZone, rules())).isFalse();
        RiskEvent unmapped = vurix("FIRE", T0.plusSeconds(10)).toBuilder().zoneId(null).build();
        assertThat(policy.canJoin(fire("OPEN"), unmapped, rules())).isFalse();
    }

    @Test
    void sameKeyWithinDedupWindowIsDuplicate() {
        RiskEvent first = vurix("FIRE", T0).toBuilder().dedupKey("HASH-1").build();

        assertThat(policy.isDuplicate(first, first.toBuilder().occurredAt(T0.plusSeconds(3)).build(), rules()))
                .isTrue();
        assertThat(policy.isDuplicate(first, first.toBuilder().occurredAt(T0.plusSeconds(4)).build(), rules()))
                .isFalse();
        assertThat(policy.isDuplicate(first, first.toBuilder().dedupKey("HASH-2").build(), rules())).isFalse();
    }
}
