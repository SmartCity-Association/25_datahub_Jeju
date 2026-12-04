package net.jwsi.datahub.master.dto;

import java.math.BigDecimal;
import java.util.Map;

import net.jwsi.datahub.common.util.Texts;

public record ChargerInfoUpdate(String chrstnNm, String chgrTypeCd, String chrgCapa, String chrgMthdCd,
        String chrstnSeCd, String chrstnSeDtlCd, String prkFeeFreeYn, String chrstnGuideCn, String userLmtYn,
        String useLmtRsn, String delYn, String delRsn, String cnvncPrvYn, String addr, String addrDtl,
        String dtlLocExpln, String rgnCd, String rgnSeDtlCd, String useAvlblTm, String instId, String instNm,
        String operInstNm, String operInstTelno, BigDecimal lat, BigDecimal lot) {

    public static ChargerInfoUpdate from(Map<String, Object> row) {
        return new ChargerInfoUpdate(text(row, "CHRSTN_NM", 100), text(row, "CHGR_TYPE_CD", 2),
                text(row, "CHRG_CAPA", 20), text(row, "CHRG_MTHD_CD", 10), text(row, "CHRSTN_SE_CD", 2),
                text(row, "CHRSTN_SE_DTL_CD", 4), yn(row, "PRK_FEE_FREE_YN"), text(row, "CHRSTN_GUIDE_CN", 500),
                yn(row, "USER_LMT_YN"), text(row, "USE_LMT_RSN", 100), text(row, "DEL_YN", 1),
                text(row, "DEL_RSN", 100), yn(row, "CNVNC_PRV_YN"), text(row, "ADDR", 150),
                text(row, "ADDR_DTL", 200), text(row, "DTL_LOC_EXPLN", 200), text(row, "RGN_CD", 2),
                text(row, "RGN_SE_DTL_CD", 5), text(row, "USE_AVLBL_TM", 50), text(row, "INST_ID", 20),
                text(row, "INST_NM", 50), text(row, "OPER_INST_NM", 50), text(row, "OPER_INST_TELNO", 20),
                number(row, "LAT"), number(row, "LOT"));
    }

    private static String text(Map<String, Object> row, String key, int max) {
        return Texts.truncate(Texts.trimToNull(row.get(key)), max);
    }

    private static String yn(Map<String, Object> row, String key) {
        String v = Texts.trimToNull(row.get(key));
        if (v == null) {
            return null;
        }
        String upper = v.toUpperCase();
        return "Y".equals(upper) || "N".equals(upper) ? upper : null;
    }

    private static BigDecimal number(Map<String, Object> row, String key) {
        String v = Texts.trimToNull(row.get(key));
        if (v == null) {
            return null;
        }
        try {
            return new BigDecimal(v);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
