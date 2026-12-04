package net.jwsi.datahub.master.vo;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class Device {
    @Size(max = 50)
    private String dvcMngNo;
    @NotBlank
    @Size(max = 50)
    private String zoneId;
    private String zoneNm;
    private String prkMngId;
    private String pkltNm;
    @NotBlank
    @Size(max = 2)
    private String dvcTypeCd;
    @NotBlank
    @Size(max = 200)
    private String dvcNm;
    @Size(max = 100)
    private String mkrNm;
    @Size(max = 100)
    private String mdlNm;
    @Size(max = 100)
    private String srlno;
    @Size(max = 500)
    private String instlLocExpln;
    @Pattern(regexp = "^$|\\d{8}", message = "YYYYMMDD 형식")
    private String instlYmd;
    @Size(max = 50)
    private String ipAddr;
    @Pattern(regexp = "[YN]")
    private String operYn = "Y";
    private String rgtrId;
    private LocalDateTime regDt;
    private String mdfrId;
    private LocalDateTime mdfcnDt;
    private LocalDateTime lastRcptnDt;
}
