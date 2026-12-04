package net.jwsi.datahub.situation.vo;

import lombok.Getter;
import lombok.Setter;
import net.jwsi.datahub.common.vo.PageSearch;

@Getter
@Setter
public class SituationSearch extends PageSearch {
    private String prkMngId;
    private String zoneId;
    private String sttnCd;
    private String sttnSttsCd;
    private String nowRiskGrdCd;
}
