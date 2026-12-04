package net.jwsi.datahub.web;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.auth.config.MaxLoginTimeFilter;
import net.jwsi.datahub.auth.service.CurrentUser;
import net.jwsi.datahub.auth.service.LoginUserService;
import net.jwsi.datahub.auth.service.WritePermission;
import net.jwsi.datahub.auth.vo.LoginUser;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.menu.service.MenuService;
import net.jwsi.datahub.menu.vo.Menu;

@ControllerAdvice(assignableTypes = PageController.class)
@RequiredArgsConstructor
public class LayoutAdvice {
    private static final String HIDDEN_MENU_URL = "/demo";

    private final MenuService menuService;
    private final DatahubProperties properties;
    private final CurrentUser currentUser;
    private final WritePermission writePermission;

    @ModelAttribute("menus")
    public List<Menu> menus() {
        List<Menu> tree = menuService.menuTree(currentUser.authority());
        tree.removeIf(m -> HIDDEN_MENU_URL.equals(m.getMenuUrl()));
        return tree;
    }

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI();
    }

    @ModelAttribute("operatorName")
    public String operatorName() {
        return currentUser.get().map(LoginUser::getUserNm).orElseGet(() -> menuService.userName(currentUser.id()));
    }

    @ModelAttribute("operatorRole")
    public String operatorRole() {
        return LoginUserService.roleName(currentUser.authority());
    }

    @ModelAttribute("canWrite")
    public boolean canWrite(HttpServletRequest request) {
        return writePermission.canWrite(request.getRequestURI());
    }

    @ModelAttribute("authEnabled")
    public boolean authEnabled() {
        return properties.getAuth().isEnabled();
    }

    @ModelAttribute("loginRemainSec")
    public Long loginRemainSec(HttpServletRequest request) {
        if (!properties.getAuth().isEnabled()) {
            return null;
        }
        long remain = MaxLoginTimeFilter.remainSeconds(request.getSession(false), properties.getAuth().getMaxLoginTime());
        return remain < 0 ? null : remain;
    }

    @ModelAttribute("menuIcons")
    public Map<Long, String> menuIcons() {
        return Map.of(1L, "monitor", 2L, "alert-triangle", 3L, "share-2", 4L, "sliders", 5L, "bar-chart-3");
    }
}
