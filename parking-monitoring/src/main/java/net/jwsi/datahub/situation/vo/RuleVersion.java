package net.jwsi.datahub.situation.vo;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class RuleVersion {
    private String pkltId;
    private String rulVerId;
    private String rulVerNm;
    private LocalDateTime aplcnBgngDt;
    private LocalDateTime aplcnEndDt;
    private String aprvSttsCd;
    private String chgRsn;
    private String rulStngJson;
    private String exmYn;
}
