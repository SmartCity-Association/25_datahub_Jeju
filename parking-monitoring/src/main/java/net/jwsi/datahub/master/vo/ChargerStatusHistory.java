package net.jwsi.datahub.master.vo;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ChargerStatusHistory {
    private Long chgrSttsNo;
    private String chgrMngNo;
    private String instId;
    private String chrstnId;
    private String chgrId;
    private String chgrSttsCd;
    private LocalDateTime sttsUpdDt;
    private LocalDateTime lastChrgBgngDt;
    private LocalDateTime lastChrgEndDt;
    private LocalDateTime nowChrgBgngDt;
}
