package net.jwsi.datahub.sop.vo;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class SopChecklistItem {
    private Long chklstNo;
    private Long sopMngNo;
    private Integer stepSn;
    private String artclCn;
    private String esntlYn;
    private String useYn;

    private String flfmtYn;
    private String flfmtMemo;
    private LocalDateTime flfmtDt;
    private String prfmrId;
    private String prfmrNm;
}
