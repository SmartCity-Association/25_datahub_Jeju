package net.jwsi.datahub.incident.vo;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ProcessHistory {
    private Long prcsHstryNo;
    private Long fnlevtNo;
    private String bfrPrcsSttsCd;
    private String chgPrcsSttsCd;
    private String prcrId;
    private String prcrNm;
    private LocalDateTime prcsDt;
    private String prcsMemo;
}
