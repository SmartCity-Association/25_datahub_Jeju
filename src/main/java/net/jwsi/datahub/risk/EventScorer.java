package net.jwsi.datahub.risk;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

@Component
public class EventScorer {
    private static final BigDecimal SIXTY = BigDecimal.valueOf(60);

    public EventScore score(RiskEvent e, RuleSet rules) {
        if (e.occurredAt() == null) {
            return EventScore.excluded(e, "발생시각 없음");
        }
        if (e.sourceType() == null || e.eventType() == null) {
            return EventScore.excluded(e, "원천유형 또는 이벤트코드 없음");
        }
        if (RiskCodes.INVALID.equals(e.qualityStatus())) {
            return EventScore.excluded(e, "무효 품질");
        }
        BigDecimal general = rules.qualityFactors().get(e.qualityStatus());
        if (general == null) {
            return EventScore.excluded(e, "정의되지 않은 품질상태: " + e.qualityStatus());
        }

        BigDecimal similarityFactor = null;
        BigDecimal quality = general;
        String reason = null;
        if (e.isSource(RiskCodes.SOUND)) {
            BigDecimal z = e.similarity();
            if (z == null || z.signum() < 0 || z.compareTo(BigDecimal.ONE) > 0) {
                quality = rules.qualityFactors().get(RiskCodes.UNKNOWN);
                reason = "유사도 없음 또는 범위 밖, 품질 미상 적용";
            } else {
                similarityFactor = RuleSet.lookup(rules.similarityFactors(), z);
                quality = general.multiply(similarityFactor).setScale(2, RoundingMode.HALF_UP);
            }
        }

        Integer base;
        BigDecimal rise = null;
        int trend = 0;
        if (e.isSource(RiskCodes.CO2)) {
            if (e.value() == null) {
                return EventScore.excluded(e, "CO2 측정값 없음");
            }
            base = RuleSet.lookup(rules.co2Bands(), e.value(), 0);
            rise = riseRate(e, rules);
            trend = rise == null ? 0 : RuleSet.lookup(rules.trendBonus(), rise, 0);
        } else {
            base = rules.baseScore(e.sourceType(), e.eventType());
        }
        int repeat = RuleSet.lookup(rules.repeatBonus(), BigDecimal.valueOf(e.repeatCount()), 0);

        if (base == null) {
            return new EventScore(e, EventScore.Status.PENDING_SCORE_RULE, null, general, similarityFactor, quality,
                    rise, trend, repeat, null, "기본점수 규칙 없음: " + e.sourceType() + "/" + e.eventType());
        }
        int weighted = BigDecimal.valueOf(base).multiply(quality).setScale(0, RoundingMode.HALF_UP).intValue();
        int score = clamp(weighted + trend + repeat);
        return new EventScore(e, EventScore.Status.SCORED, base, general, similarityFactor, quality, rise, trend,
                repeat, score, reason);
    }

    BigDecimal riseRate(RiskEvent e, RuleSet rules) {
        if (e.previousValue() == null || e.elapsedSec() == null || e.elapsedSec().signum() <= 0) {
            return null;
        }
        BigDecimal maxGapSec = BigDecimal.valueOf(rules.defaults().co2MaxSampleGapMin() * 60L);
        if (e.elapsedSec().compareTo(maxGapSec) > 0) {
            return null;
        }
        BigDecimal rate = e.value().subtract(e.previousValue()).multiply(SIXTY)
                .divide(e.elapsedSec(), 3, RoundingMode.HALF_UP);
        return rate.signum() < 0 ? BigDecimal.ZERO.setScale(3) : rate;
    }

    static int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }
}
