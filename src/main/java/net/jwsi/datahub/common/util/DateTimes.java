package net.jwsi.datahub.common.util;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateTimes {
    public static final ZoneId KST = ZoneId.of("Asia/Seoul");
    public static final DateTimeFormatter COMPACT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final DateTimeFormatter SPACED = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DateTimes() {
    }

    public static LocalDateTime parseIso(String value) {
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException e) {
            return OffsetDateTime.parse(value).atZoneSameInstant(KST).toLocalDateTime();
        }
    }

    public static LocalDateTime toLocal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Timestamp ts) {
            return ts.toLocalDateTime();
        }
        if (value instanceof LocalDateTime ldt) {
            return ldt;
        }
        if (value instanceof OffsetDateTime odt) {
            return odt.atZoneSameInstant(KST).toLocalDateTime();
        }
        if (value instanceof Date d) {
            return d.toLocalDate().atStartOfDay();
        }
        if (value instanceof LocalDate d) {
            return d.atStartOfDay();
        }
        String s = String.valueOf(value).trim();
        if (s.isEmpty()) {
            return null;
        }
        try {
            if (s.matches("\\d{14}")) {
                return LocalDateTime.parse(s, COMPACT);
            }
            if (s.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}.*")) {
                return LocalDateTime.parse(s.substring(0, 19), SPACED);
            }
            return parseIso(s);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static Long secondsBetween(LocalDateTime from, LocalDateTime to) {
        if (from == null || to == null) {
            return null;
        }
        ZoneId zoneId = ZoneId.of("Asia/Seoul");
        long seconds = Duration.between(from.atZone(zoneId), to.atZone(zoneId)).toSeconds();

        return Math.max(0, seconds);
    }
}
