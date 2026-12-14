package net.jwsi.datahub.situation.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;
import net.jwsi.datahub.common.code.Codes;
import net.jwsi.datahub.risk.EventScore;
import net.jwsi.datahub.risk.RiskEvent;

@Data
public class NormEvent {
    private Long evtId;
    private Long souEvtId;
    private String souEvtTypeCd;
    private String evtTypeCd;
    private String dvcMngNo;
    private String chgrMngNo;
    private Long chgrSttsNo;
    private String zoneId;
    private String evtSttsCd;
    private BigDecimal evtVal;
    private String evtUnitCd;
    private BigDecimal bfrDnstVal;
    private BigDecimal msrmtElpsVal;
    private BigDecimal dnstIflrt;
    private Integer reptNmtm;
    private BigDecimal simlrtyVal;
    private String qltySttsCd;
    private BigDecimal gnrlQltyCfc;
    private BigDecimal simlrtyCfc;
    private BigDecimal qltyCfc;
    private Integer bscScr;
    private Integer iflrtCrctScr;
    private Integer reptCrctScr;
    private Integer evtScr;
    private LocalDateTime evtOcrnDt;
    private LocalDateTime rcptnDt;
    private String dpcnId;
    private String prcsSttsCd;
    private String orgnlEvtJson;

    private String prkMngId;
    private String zoneNm;
    private String dvcNm;
    private String bssRoleCd;
    private String lnkgYn;
    private BigDecimal tmDiffVl;
    private String exclRsn;

    public static NormEvent of(String souEvtTypeCd, String evtTypeCd, LocalDateTime evtOcrnDt) {
        NormEvent e = new NormEvent();
        e.souEvtTypeCd = souEvtTypeCd;
        e.evtTypeCd = evtTypeCd;
        e.evtOcrnDt = evtOcrnDt;
        e.evtSttsCd = Codes.EVT_ACTIVE;
        return e;
    }

    public void locate(String prkMngId, String zoneId, String zoneNm) {
        this.prkMngId = prkMngId;
        this.zoneId = zoneId;
        this.zoneNm = zoneNm;
    }

    public RiskEvent toRiskEvent() {
        return RiskEvent.builder().eventId(String.valueOf(evtId)).sourceType(souEvtTypeCd).eventType(evtTypeCd)
                .deviceId(dvcMngNo).chargerId(chgrMngNo).parkingId(prkMngId).zoneId(zoneId)
                .value("SOUND".equals(souEvtTypeCd) ? null : evtVal).previousValue(bfrDnstVal)
                .elapsedSec(msrmtElpsVal).similarity(simlrtyVal).qualityStatus(qltySttsCd).repeatCount(reptNmtm)
                .active(!"CLEARED".equals(evtSttsCd)).dedupKey(dpcnId).occurredAt(evtOcrnDt).build();
    }

    public void apply(EventScore score) {
        gnrlQltyCfc = score.generalFactor();
        simlrtyCfc = score.similarityFactor();
        qltyCfc = score.qualityFactor();
        bscScr = score.baseScore();
        dnstIflrt = score.riseRate();
        iflrtCrctScr = score.trendBonus();
        reptCrctScr = score.repeatBonus();
        evtScr = score.score();
        prcsSttsCd = score.status().name();
    }
}
