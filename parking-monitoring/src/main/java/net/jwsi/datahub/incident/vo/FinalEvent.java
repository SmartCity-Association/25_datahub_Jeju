package net.jwsi.datahub.incident.vo;

import java.time.LocalDateTime;

import lombok.Data;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.risk.RiskGrade;
import net.jwsi.datahub.risk.SituationCode;

@Data
public class FinalEvent {
    private Long fnlevtNo;
    private String zoneId;
    private String zoneNm;
    private String prkMngId;
    private String pkltNm;
    private String sttnId;
    private String sttnCd;
    private String riskLvlCd;
    private String prcsSttsCd;
    private LocalDateTime ocrnDt;
    private Long videoEvtNo;
    private Long sndEvtNo;
    private Long coEvtNo;
    private LocalDateTime cmptnDt;
    private String rgtrId;
    private LocalDateTime regDt;
    private String mdfrId;
    private LocalDateTime mdfcnDt;

    private Integer riskScr;
    private String sttnSttsCd;
    private String chgrMngNo;
    private String prcrId;
    private String prcrNm;

    public String getSttnNm() {
        return SituationCode.labelOf(sttnCd);
    }

    public String getRiskLvlNm() {
        return RiskGrade.labelOf(riskLvlCd);
    }

    public String getPrcsSttsNm() {
        return Codes.statusName(prcsSttsCd);
    }
}
