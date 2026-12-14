package net.jwsi.datahub.situation.vo;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ResponseAction {
    private String crspActnId;
    private String sttnId;
    private String actnTypeCd;
    private String actnSttsCd;
    private String actnTrgt;
    private LocalDateTime dmndDt;
    private LocalDateTime idntyDt;
    private LocalDateTime actnEndDt;
    private String actnOpnn;
    private String oprtrId;
}
