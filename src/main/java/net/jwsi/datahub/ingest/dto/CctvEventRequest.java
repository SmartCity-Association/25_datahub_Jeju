package net.jwsi.datahub.ingest.dto;

import lombok.Data;

@Data
public class CctvEventRequest {
    private String prkplceNo;
    private String cctvNo;
    private String eventCd;
    private String svrityGrad;
    private String occrDt;
}
