package net.jwsi.datahub.ingest.dto;

import lombok.Data;

@Data
public class SoundEventRequest {
    private String prkplceNo;
    private String sensrNo;
    private String soundTyCd;
    private String occrDt;
    private String drctCd;
    private String smlrtRt;
}
