package net.jwsi.datahub.risk;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Builder;

@Builder(toBuilder = true)
public record RiskEvent(String eventId, String sourceType, String eventType, String deviceId, String chargerId,
        String parkingId, String zoneId, BigDecimal value, BigDecimal previousValue, BigDecimal elapsedSec,
        BigDecimal similarity, String qualityStatus, Integer repeatCount, Boolean active, String dedupKey,
        LocalDateTime occurredAt) {

    public RiskEvent {
        qualityStatus = qualityStatus == null ? RiskCodes.GOOD : qualityStatus;
        repeatCount = repeatCount == null || repeatCount < 1 ? 1 : repeatCount;
        active = active == null || active;
    }

    public boolean isSource(String source) {
        return source.equals(sourceType);
    }
}
