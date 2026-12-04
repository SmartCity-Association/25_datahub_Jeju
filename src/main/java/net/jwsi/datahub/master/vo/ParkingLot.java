package net.jwsi.datahub.master.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ParkingLot {
    private String prkMngId;
    private String pkltNm;
    private String rdnmadrNm;
    private BigDecimal lat;
    private BigDecimal lot;
    private Integer prkCmprtCo;
    private String ctprvnNm;
    private String sigunguNm;
    private String prkChrgSeCd;
    private String prkChrgSeNm;
    private String mnathCd;
    private String mnathNm;
    private LocalDateTime syncDt;

    private Integer bscRndTm;
    private String sunOperBgngTm;
    private String sunOperEndTm;
    private String monOperBgngTm;
    private String monOperEndTm;
    private String tueOperBgngTm;
    private String tueOperEndTm;
    private String wedOperBgngTm;
    private String wedOperEndTm;
    private String thuOperBgngTm;
    private String thuOperEndTm;
    private String friOperBgngTm;
    private String friOperEndTm;
    private String satOperBgngTm;
    private String satOperEndTm;
    private String hldayOperBgngTm;
    private String hldayOperEndTm;
    private Integer bscTm;
    private Integer bscChrg;
    private Integer addUnitTm;
    private Integer addUnitChrg;
    private Integer dayChrg;
    private Integer mtChrg;

    private Integer prkPosblCmprtCo;
    private LocalDateTime realtmSyncDt;

    private Integer zoneCnt;
    private Integer chargerCnt;
    private Integer deviceCnt;
    private Integer openEventCnt;
    private Integer totalEventCnt;
    private String currentRiskLvlCd;
}
