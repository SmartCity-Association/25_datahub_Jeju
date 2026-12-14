package net.jwsi.datahub.incident.vo;

import lombok.Getter;
import lombok.Setter;
import net.jwsi.datahub.common.vo.PageSearch;

@Getter
@Setter
public class IncidentSearch extends PageSearch {
    private String prkMngId;
    private String pkltNm;
    private String zoneId;
    private String sttnCd;
    private String riskLvlCd;
    private String prcsSttsCd;
    private boolean ignoreStatus;
}
