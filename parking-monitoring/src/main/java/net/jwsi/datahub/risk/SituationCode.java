package net.jwsi.datahub.risk;

public enum SituationCode {
    EV_FIRE_RUNAWAY("01", "충전 중 화재·열폭주 의심", "fire", true),
    FIRE_GENERAL("02", "일반 화재·연기", "fire", true),
    EV_CHARGER_COLLISION("03", "차량 충돌", "collision", true),
    HUMAN_EMERGENCY("04", "인명 긴급상황", "human", true),
    SECURITY_DAMAGE("05", "보안·시설훼손", "security", false),
    VENTILATION("06", "CO₂·환기 이상", "co2", false),
    EV_CHARGER_FAULT("07", "충전기 상태 이상", "deviceFault", false),
    MONITORING_GAP("08", "감시·통신 공백", "deviceFault", false),
    EV_OCCUPANCY("09", "충전 완료 후 장기점유", "occupancy", false),
    OTHER("10", "기타", null, false);

    private final String code;
    private final String label;
    private final String windowKey;
    private final boolean chargingSensitive;

    SituationCode(String code, String label, String windowKey, boolean chargingSensitive) {
        this.code = code;
        this.label = label;
        this.windowKey = windowKey;
        this.chargingSensitive = chargingSensitive;
    }

    public String label() {
        return label;
    }

    public String windowKey() {
        return windowKey;
    }

    public boolean chargingSensitive() {
        return chargingSensitive;
    }

    public boolean sameIncident(SituationCode other) {
        if (other == null) {
            return false;
        }
        return this == other || ("fire".equals(windowKey) && "fire".equals(other.windowKey));
    }

    public boolean urgent() {
        return ordinal() <= SECURITY_DAMAGE.ordinal();
    }

    public int priority() {
        return ordinal() + 1;
    }

    public String code() {
        return code;
    }

    public static SituationCode ofCode(String code) {
        for (SituationCode s : values()) {
            if (s.code().equals(code) || s.name().equals(code)) {
                return s;
            }
        }
        return null;
    }

    public static String labelOf(String code) {
        SituationCode s = ofCode(code);
        return s == null ? code : s.label;
    }
}
