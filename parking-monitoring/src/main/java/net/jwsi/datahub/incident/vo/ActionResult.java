package net.jwsi.datahub.incident.vo;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ActionResult {
    private Long actnRsltNo;
    @NotNull
    private Long fnlevtNo;
    @Size(max = 4000)
    private String onstCnfmCn;
    @Size(max = 4000)
    private String chrgrMemo;
    @Pattern(regexp = "[YN]")
    private String actnCmptnYn = "N";
    private String rgtrId;
    private LocalDateTime regDt;
}
