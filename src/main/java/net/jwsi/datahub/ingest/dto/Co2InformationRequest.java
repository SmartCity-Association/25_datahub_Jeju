package net.jwsi.datahub.ingest.dto;

import lombok.Data;

@Data
public class Co2InformationRequest {
    private String prkplceNo;
    private String sensrNo;
    private String co2;
    private String referenceDt;
}
