package net.jwsi.datahub.situation.vo;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class CalcHistory {
    private String riskCalcId;
    private String sttnId;
    private String zoneId;
    private String rulVerId;
    private Long rprsEvtId;
    private Integer baseScr;
    private Integer crossScr;
    private Integer chargeScr;
    private Integer sumScr;
    private Integer limitScr;
    private Integer upperScr;
    private Integer lowerScr;
    private Integer resultScr;
    private String riskGrdCd;
    private String calcSttsCd;
    private String calcRsn;
    private String calcExplnJson;
    private LocalDateTime calcDt;
}
