package net.jwsi.datahub.master.dto;

import java.time.LocalDateTime;

public record ChargerStatusUpdate(String chgrSttsCd, LocalDateTime sttsUpdDt, LocalDateTime lastChrgBgngDt,
        LocalDateTime lastChrgEndDt, LocalDateTime nowChrgBgngDt) {
}
