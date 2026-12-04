package net.jwsi.datahub.menu.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.menu.mapper.MenuMapper;
import net.jwsi.datahub.menu.vo.Menu;

@Service
@RequiredArgsConstructor
public class MenuService {
    private final MenuMapper menuMapper;

    public List<Menu> menuTree(String authrtCd) {
        Map<Long, Menu> roots = new LinkedHashMap<>();
        List<Menu> children = new ArrayList<>();
        for (Menu m : menuMapper.selectMenusByAuthority(authrtCd)) {
            if (m.getUpperMenuId() == null) {
                roots.put(m.getMenuId(), m);
            } else {
                children.add(m);
            }
        }
        for (Menu c : children) {
            Menu parent = roots.get(c.getUpperMenuId());
            if (parent != null) {
                parent.getChildren().add(c);
            }
        }
        List<Menu> tree = new ArrayList<>(roots.values());
        tree.sort((a, b) -> Integer.compare(a.getMenuSeq(), b.getMenuSeq()));
        return tree;
    }

    public boolean canWrite(String authrtCd, String menuUrl) {
        return menuMapper.countWritable(authrtCd, menuUrl) > 0;
    }

    public String userName(String userId) {
        String name = menuMapper.selectUserName(userId);
        return name == null ? userId : name;
    }
}
