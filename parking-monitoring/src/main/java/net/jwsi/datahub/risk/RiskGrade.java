package net.jwsi.datahub.risk;

public enum RiskGrade {
    NORMAL("00", "정상"),
    WATCH("01", "관심"),
    CAUTION("02", "주의"),
    WARNING("03", "경계"),
    CRITICAL("04", "심각");

    private final String code;
    private final String label;

    RiskGrade(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String code() {
        return code;
    }

    public String label() {
        return label;
    }

    public boolean atLeast(RiskGrade other) {
        return ordinal() >= other.ordinal();
    }

    public static RiskGrade ofCode(String code) {
        for (RiskGrade grade : values()) {
            if (grade.code.equals(code) || grade.name().equals(code)) {
                return grade;
            }
        }
        return null;
    }

    public static String labelOf(String code) {
        RiskGrade grade = ofCode(code);
        return grade == null ? code : grade.label;
    }
}
