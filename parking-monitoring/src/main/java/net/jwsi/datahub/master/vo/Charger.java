package net.jwsi.datahub.master.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class Charger {
    private String chgrMngNo;
    private String zoneId;
    private String zoneNm;
    private String prkMngId;
    private String pkltNm;
    private String chrstnNm;
    private String chrstnId;
    private String chgrId;
    private String chgrTypeCd;
    private String addr;
    private String addrDtl;
    private String dtlLocExpln;
    private BigDecimal lat;
    private BigDecimal lot;
    private String useAvlblTm;
    private String instId;
    private String instNm;
    private String operInstNm;
    private String operInstTelno;
    private String chgrSttsCd;
    private LocalDateTime sttsUpdDt;
    private LocalDateTime lastChrgBgngDt;
    private LocalDateTime lastChrgEndDt;
    private LocalDateTime nowChrgBgngDt;
    private String chrgCapa;
    private String chrgMthdCd;
    private String prkFeeFreeYn;
    private String instlYr;
    private String flrCnt;
    private String flrSeCd;
    private LocalDateTime syncDt;
    private Long lastSttsNo;
}
