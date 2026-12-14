package net.jwsi.datahub.ingest.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;
import net.jwsi.datahub.common.code.SensorKind;

@Data
public class RawEvent {
    private SensorKind sensorKind;
    private Long evtNo;
    private String zoneId;
    private String zoneNm;
    private String prkMngId;
    private String pkltNm;
    private String evtTypeCd;
    private String evtTypeNm;
    private String drctCd;
    private BigDecimal smlrtRt;
    private BigDecimal coCncn;
    private LocalDateTime ocrnDt;
    private LocalDateTime rcptnDt;

    private Long evtId;
    private String normEvtTypeCd;
    private Integer evtScr;
    private String evtPrcsSttsCd;
    private String dvcMngNo;
    private String dvcNm;
    private String sttnId;
    private Long fnlevtNo;
}
