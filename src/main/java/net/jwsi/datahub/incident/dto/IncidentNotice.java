package net.jwsi.datahub.incident.dto;

public record IncidentNotice(Long fnlevtNo, String sttsCd) {
    public static final String OCCURRED = "01";
    public static final String RELEASED = "02";

    public static IncidentNotice occurred(Long fnlevtNo) {
        return new IncidentNotice(fnlevtNo, OCCURRED);
    }

    public static IncidentNotice released(Long fnlevtNo) {
        return new IncidentNotice(fnlevtNo, RELEASED);
    }

    public boolean release() {
        return RELEASED.equals(sttsCd);
    }

    public String key() {
        return fnlevtNo + ":" + sttsCd;
    }
}
