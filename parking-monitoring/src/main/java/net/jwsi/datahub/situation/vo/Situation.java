package net.jwsi.datahub.situation.vo;

import java.time.LocalDateTime;

import lombok.Data;
import net.jwsi.datahub.risk.RiskGrade;
import net.jwsi.datahub.risk.SituationCode;

@Data
public class Situation {
    private String sttnId;
    private String zoneId;
    private String zoneNm;
    private String prkMngId;
    private String pkltNm;
    private String chgrMngNo;
    private String sttnCd;
    private Long rprsEvtId;
    private String sttnSttsCd;
    private LocalDateTime frstOcrnDt;
    private LocalDateTime lastMdfcnDt;
    private LocalDateTime endDt;
    private Integer nowRiskScr;
    private String nowRiskGrdCd;
    private String rulVerId;
    private String calcSttsCd;
    private LocalDateTime lastEvtDt;
    private Integer eventCnt;
    private Long fnlevtNo;

    public String getSttnNm() {
        return SituationCode.labelOf(sttnCd);
    }

    public String getNowRiskGrdNm() {
        return nowRiskGrdCd == null ? "점수 대기" : RiskGrade.labelOf(nowRiskGrdCd);
    }
}
