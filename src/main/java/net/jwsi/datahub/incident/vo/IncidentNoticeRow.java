package net.jwsi.datahub.incident.vo;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class IncidentNoticeRow {
    private Long fnlevtNo;
    private String prkMngId;
    private String pkltNm;
    private String zoneId;
    private String zoneNm;
    private String dvcMngNo;
    private String dvcNm;
    private String sttnCd;
    private String riskLvlCd;
    private Integer riskScr;
    private String prcsSttsCd;
    private LocalDateTime ocrnDt;
    private LocalDateTime cmptnDt;
}
