package net.jwsi.datahub.auth.vo;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class LoginHistory {
    private Long lgnHstryNo;
    private String userMngNo;
    private LocalDateTime lgnDt;
    private String cntnIpAddr;
    private String acssRsltCd;
}
