package net.jwsi.datahub.menu.vo;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class Menu {
    private Long menuId;
    private String menuNm;
    private String menuUrl;
    private Long upperMenuId;
    private Integer menuSeq;
    private List<Menu> children = new ArrayList<>();
}
