package net.jwsi.datahub.risk;

import java.time.LocalDateTime;

public record ChargerState(String statusId, String chargerId, String zoneId, String statusCode, boolean valid,
        LocalDateTime statusAt, LocalDateTime lastChargeEndAt) {
}
