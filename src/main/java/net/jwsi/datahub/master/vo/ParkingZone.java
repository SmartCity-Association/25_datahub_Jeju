package net.jwsi.datahub.master.vo;

import lombok.Data;

@Data
public class ParkingZone {
    private String zoneId;
    private String prkMngId;
    private String pkltNm;
    private String zoneNm;
    private String flrCnt;
    private String flrSeCd;
    private String zoneSeCd;
    private String useYn;
    private String rmrkCn;
    private Integer chargerCnt;
    private Integer deviceCnt;

    public boolean charging() {
        return "2".equals(zoneSeCd);
    }
}
