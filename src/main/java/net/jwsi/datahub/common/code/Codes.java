package net.jwsi.datahub.common.code;

import java.util.Set;

public final class Codes {
    private Codes() {
    }

    public static final String PRCS_RECEIPT = "01";
    public static final String PRCS_IN_PROGRESS = "02";
    public static final String PRCS_DONE = "03";
    public static final String PRCS_FALSE_ALARM = "04";

    public static final String LINK_NORMAL = "01";
    public static final String LINK_ERROR = "02";
    public static final String LINK_TYPE_PARKING = "01";
    public static final String LINK_TYPE_CHARGER = "02";
    public static final String LINK_TYPE_EVENT = "04";

    public static final String CHGR_CHARGING = "3";
    private static final Set<String> CHGR_ABNORMAL = Set.of("1", "4", "5");

    public static final String ZONE_CHARGING = "2";

    public static final String STTN_OPEN = "OPEN";
    public static final String STTN_UPDATED = "UPDATED";
    public static final String STTN_ACKNOWLEDGED = "ACKNOWLEDGED";
    public static final String STTN_RESOLVED = "RESOLVED";
    public static final String STTN_CLOSED = "CLOSED";

    public static final String ACTN_REQUESTED = "REQUESTED";
    public static final String ACTN_ACKNOWLEDGED = "ACKNOWLEDGED";
    public static final String ACTN_DONE = "DONE";
    public static final String ACTN_CANCELLED = "CANCELLED";
    public static final String ACTN_EXPIRED = "EXPIRED";

    public static final String EVT_SCORED = "SCORED";
    public static final String EVT_PENDING = "PENDING_SCORE_RULE";
    public static final String EVT_EXCLUDED = "EXCLUDED";
    public static final String EVT_DUPLICATE = "DUPLICATE";
    public static final String EVT_IGNORED = "IGNORED";
    public static final String EVT_ACTIVE = "ACTIVE";

    public static boolean isChargerAbnormal(String chgrSttsCd) {
        return chgrSttsCd != null && CHGR_ABNORMAL.contains(chgrSttsCd);
    }

    public static boolean isOpenIncident(String prcsSttsCd) {
        return PRCS_RECEIPT.equals(prcsSttsCd) || PRCS_IN_PROGRESS.equals(prcsSttsCd);
    }

    public static String statusName(String code) {
        return switch (code == null ? "" : code) {
            case PRCS_RECEIPT -> "접수";
            case PRCS_IN_PROGRESS -> "처리중";
            case PRCS_DONE -> "완료";
            case PRCS_FALSE_ALARM -> "오탐";
            default -> code;
        };
    }
}
