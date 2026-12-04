package net.jwsi.datahub.sop.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SopFulfillRequest {
    @NotNull
    private Long fnlevtNo;
    @NotNull
    private Long chklstNo;
    @Pattern(regexp = "[YN]")
    private String flfmtYn = "Y";
    @Size(max = 2000)
    private String flfmtMemo;
}
