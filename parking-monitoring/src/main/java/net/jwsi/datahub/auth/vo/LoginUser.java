package net.jwsi.datahub.auth.vo;

import java.io.Serializable;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class LoginUser implements Serializable {
    private String userMngNo;
    private String userId;
    private String userNm;
    private String emlAddr;
    private String authrtCd;
    private String useYn;
    private LocalDateTime lastLgnDt;
}
