package net.jwsi.datahub.sop.vo;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class Sop {
    private Long sopMngNo;
    private String sopNm;
    private String sttnCd;
    private String minRiskLvlCd;
    private String sopExpln;
    private Integer prrtyRnkyRnk;
    private String useYn;
    private String aplcnBgngYmd;
    private String aplcnEndYmd;
    private Integer itemCnt;
    private List<SopChecklistItem> items = new ArrayList<>();

    public long countRemainingEssential() {
        return items.stream().filter(i -> "Y".equals(i.getEsntlYn()) && !"Y".equals(i.getFlfmtYn())).count();
    }
}
