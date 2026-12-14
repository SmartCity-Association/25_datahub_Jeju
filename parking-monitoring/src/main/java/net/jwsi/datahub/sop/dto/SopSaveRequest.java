package net.jwsi.datahub.sop.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SopSaveRequest {
    private Long sopMngNo;
    @NotBlank
    @Size(max = 200)
    private String sopNm;
    @Pattern(regexp = "0[1-9]|10")
    private String sttnCd;
    @Pattern(regexp = "0[1-4]")
    private String minRiskLvlCd;
    @Size(max = 2000)
    private String sopExpln;
    private Integer prrtyRnkyRnk = 1;
    @Pattern(regexp = "[YN]")
    private String useYn = "Y";
    @Pattern(regexp = "^$|\\d{8}", message = "YYYYMMDD 형식")
    private String aplcnBgngYmd;
    @Pattern(regexp = "^$|\\d{8}", message = "YYYYMMDD 형식")
    private String aplcnEndYmd;
    @Valid
    private List<Item> items = new ArrayList<>();
    private String userId;

    @Data
    public static class Item {
        private Long chklstNo;
        private Integer stepSn;
        @NotBlank
        @Size(max = 2000)
        private String artclCn;
        @Pattern(regexp = "[YN]")
        private String esntlYn = "N";
    }
}
