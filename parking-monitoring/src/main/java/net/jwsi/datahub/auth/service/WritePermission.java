package net.jwsi.datahub.auth.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.menu.service.MenuService;

@Component
@RequiredArgsConstructor
public class WritePermission {
    private final MenuService menuService;
    private final CurrentUser currentUser;
    private final DatahubProperties properties;

    public boolean canWrite(String menuUrl) {
        return !properties.getAuth().isEnabled() || menuService.canWrite(currentUser.authority(), menuUrl);
    }

    public void require(String menuUrl) {
        if (!canWrite(menuUrl)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "등록·수정 권한이 없습니다. 관리자 또는 매니저 권한이 필요합니다.");
        }
    }
}
