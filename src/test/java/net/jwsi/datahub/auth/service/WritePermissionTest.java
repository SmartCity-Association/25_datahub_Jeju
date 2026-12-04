package net.jwsi.datahub.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import net.jwsi.datahub.common.api.ApiException;
import net.jwsi.datahub.config.DatahubProperties;
import net.jwsi.datahub.menu.service.MenuService;

class WritePermissionTest {

    @Test
    void everyoneWritesWhenLoginDisabled() {
        DatahubProperties properties = new DatahubProperties();
        WritePermission permission = new WritePermission(mock(MenuService.class), mock(CurrentUser.class), properties);
        assertThat(permission.canWrite("/ops/sop")).isTrue();
    }

    @Test
    void menuWriteFlagDecidesWhenLoginEnabled() {
        DatahubProperties properties = new DatahubProperties();
        properties.getAuth().setEnabled(true);
        MenuService menus = mock(MenuService.class);
        CurrentUser user = mock(CurrentUser.class);
        when(user.authority()).thenReturn("OPERATOR");
        when(menus.canWrite("OPERATOR", "/ops/sop")).thenReturn(false);
        when(menus.canWrite("OPERATOR", "/events/final")).thenReturn(true);
        WritePermission permission = new WritePermission(menus, user, properties);

        assertThat(permission.canWrite("/events/final")).isTrue();
        assertThatThrownBy(() -> permission.require("/ops/sop")).isInstanceOf(ApiException.class)
                .hasMessageContaining("관리자 또는 매니저");
    }
}
