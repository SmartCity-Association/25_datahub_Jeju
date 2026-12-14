package net.jwsi.datahub.common.util;

public final class Texts {
    private Texts() {
    }

    public static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public static String trimToNull(Object value) {
        if (value == null) {
            return null;
        }
        String s = String.valueOf(value).trim();
        return s.isEmpty() ? null : s;
    }

    public static String singleLine(String value, int max) {
        if (value == null) {
            return null;
        }
        return truncate(value.replaceAll("\\p{Cntrl}+", " ").trim(), max);
    }

    public static String truncate(String value, int max) {
        if (value == null || value.isEmpty()) {
            return null;
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}
