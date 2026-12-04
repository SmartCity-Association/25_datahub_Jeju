package net.jwsi.datahub.risk;

import java.util.Set;

public final class RiskCodes {
    private RiskCodes() {
    }

    public static final String VURIX = "VURIX";
    public static final String SOUND = "SOUND";
    public static final String CO2 = "CO2";
    public static final String EV_CHARGER = "EV_CHARGER";
    public static final String DEVICE = "DEVICE";

    public static final Set<String> INDEPENDENT_SOURCES = Set.of(VURIX, SOUND, CO2);

    public static final String GOOD = "GOOD";
    public static final String DEGRADED = "DEGRADED";
    public static final String UNKNOWN = "UNKNOWN";
    public static final String INVALID = "INVALID";

    public static final String RESOLVED = "RESOLVED";
    public static final String CLOSED = "CLOSED";
}
