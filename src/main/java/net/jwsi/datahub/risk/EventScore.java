package net.jwsi.datahub.risk;

import java.math.BigDecimal;

public record EventScore(RiskEvent event, Status status, Integer baseScore, BigDecimal generalFactor,
        BigDecimal similarityFactor, BigDecimal qualityFactor, BigDecimal riseRate, int trendBonus, int repeatBonus,
        Integer score, String reason) {

    public enum Status {
        SCORED, PENDING_SCORE_RULE, EXCLUDED
    }

    public boolean usable() {
        return status != Status.EXCLUDED;
    }

    public boolean scored() {
        return status == Status.SCORED;
    }

    static EventScore excluded(RiskEvent event, String reason) {
        return new EventScore(event, Status.EXCLUDED, null, null, null, null, null, 0, 0, null, reason);
    }
}
