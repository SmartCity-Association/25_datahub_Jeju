package net.jwsi.datahub.ingest.vo;

import lombok.Getter;
import lombok.Setter;
import net.jwsi.datahub.common.vo.PageSearch;

@Getter
@Setter
public class RawEventSearch extends PageSearch {
    private String sensorKind;
    private String prkMngId;
    private String pkltNm;
    private String zoneId;
    private String evtTypeCd;
}
