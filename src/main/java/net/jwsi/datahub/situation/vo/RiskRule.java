package net.jwsi.datahub.situation.vo;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class RiskRule {
    private String pkltId;
    private String rulVerId;
    private String riskRulId;
    private String rulClsfCd;
    private String souTypeCd;
    private String evtTypeCd;
    private String sttnCd;
    private BigDecimal minVl;
    private BigDecimal maxVl;
    private Integer bscScr;
    private Integer crctScr;
    private Integer uplmtScr;
    private Integer llmtScr;
    private String rulParamJson;
    private String useYn;
}
