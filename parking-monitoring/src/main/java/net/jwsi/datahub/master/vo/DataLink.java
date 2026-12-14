package net.jwsi.datahub.master.vo;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class DataLink {
    private Long linkSttsMngNo;
    private String linkDataTypeCd;
    private String prkMngId;
    private String pkltNm;
    private String linkInfoNm;
    private String linkInfoSeCd;
    private String linkMthdCd;
    private String pvsnInstNm;
    private String useInstNm;
    private Integer collCycMin;
    private String linkSttsCd;
    private String errCn;
    private LocalDateTime mdfcnDt;
}
