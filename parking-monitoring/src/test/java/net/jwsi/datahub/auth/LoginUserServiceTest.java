package net.jwsi.datahub.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import net.jwsi.datahub.auth.mapper.LoginUserMapper;
import net.jwsi.datahub.auth.service.LoginUserService;
import net.jwsi.datahub.auth.vo.LoginUser;
import net.jwsi.datahub.config.DatahubProperties;

class LoginUserServiceTest {
    private static final String SUB = "user.8c5ab3ee-e295-4402-ba67-55f0b4355b9d";

    private LoginUserMapper mapper;
    private DatahubProperties properties;
    private LoginUserService service;

    @BeforeEach
    void setUp() {
        mapper = mock(LoginUserMapper.class);
        properties = new DatahubProperties();
        service = new LoginUserService(mapper, properties);
    }

    @Test
    void firstLoginCreatesOperatorWithShortManagementNumber() {
        when(mapper.selectMaxUserSeq()).thenReturn(2);

        LoginUser user = service.login(SUB, "홍길동", "user@example.com", List.of());

        ArgumentCaptor<LoginUser> saved = ArgumentCaptor.forClass(LoginUser.class);
        verify(mapper).insertUser(saved.capture());
        assertThat(saved.getValue().getUserMngNo()).isEqualTo("U0003");
        assertThat(saved.getValue().getUserId()).isEqualTo(SUB);
        assertThat(user.getAuthrtCd()).isEqualTo(LoginUserService.AUTH_OPERATOR);
        assertThat(user.getUseYn()).isEqualTo("Y");
    }

    @Test
    void existingUserIsUpdatedAndKeepsAuthorityWithoutAdminGroups() {
        LoginUser existing = user("U0007", "Y", "ADMIN");
        when(mapper.selectByUserId(SUB)).thenReturn(existing);

        LoginUser user = service.login(SUB, "새 이름", "new@example.com", List.of("etc"));

        verify(mapper).updateLogin(existing);
        verify(mapper, never()).insertUser(any());
        assertThat(user.getUserNm()).isEqualTo("새 이름");
        assertThat(user.getAuthrtCd()).isEqualTo("ADMIN");
    }

    @Test
    void adminGroupDecidesAuthority() {
        properties.getAuth().setAdminGroups(List.of("dhub2-admin"));
        LoginUser existing = user("U0007", "Y", "OPERATOR");
        when(mapper.selectByUserId(SUB)).thenReturn(existing);

        assertThat(service.login(SUB, "a", null, List.of("dhub2-admin")).getAuthrtCd()).isEqualTo("ADMIN");
        assertThat(service.login(SUB, "a", null, List.of("viewer")).getAuthrtCd()).isEqualTo("OPERATOR");
    }

    @Test
    void dhubTypeDecidesAuthorityOverGroups() {
        properties.getAuth().setAdminGroups(List.of("dhub2-admin"));
        LoginUser existing = user("U0007", "Y", "ADMIN");
        when(mapper.selectByUserId(SUB)).thenReturn(existing);

        String general = LoginUserService.authorityOf("");
        assertThat(service.login(SUB, "a", null, List.of("dhub2-admin"), general).getAuthrtCd()).isEqualTo("OPERATOR");
        assertThat(service.login(SUB, "a", null, List.of(), LoginUserService.authorityOf("manager")).getAuthrtCd())
                .isEqualTo("MANAGER");
        assertThat(LoginUserService.authorityOf("admin")).isEqualTo("ADMIN");
        assertThat(LoginUserService.authorityOf(null)).isEqualTo("OPERATOR");
        assertThat(LoginUserService.roleName("MANAGER")).isEqualTo("매니저");
    }

    @Test
    void disabledUserIsReturnedWithoutUpdate() {
        when(mapper.selectByUserId(SUB)).thenReturn(user("U0007", "N", "OPERATOR"));

        LoginUser user = service.login(SUB, "a", null, List.of());

        assertThat(user.getUseYn()).isEqualTo("N");
        verify(mapper, never()).updateLogin(any());
    }

    @Test
    void allowedGroupsIgnoreBlankEntries() {
        assertThat(service.allowed(List.of())).isTrue();
        properties.getAuth().setAllowedGroups(List.of(""));
        assertThat(service.allowed(List.of())).isTrue();
        properties.getAuth().setAllowedGroups(List.of("parking-ops"));
        assertThat(service.allowed(List.of("other"))).isFalse();
        assertThat(service.allowed(List.of("parking-ops"))).isTrue();
    }

    @Test
    void missingNameFallsBackToSubject() {
        when(mapper.selectMaxUserSeq()).thenReturn(0);

        assertThat(service.login(SUB, null, null, List.of()).getUserNm()).isEqualTo(SUB);
    }

    private static LoginUser user(String no, String useYn, String authrtCd) {
        LoginUser u = new LoginUser();
        u.setUserMngNo(no);
        u.setUserId(SUB);
        u.setUserNm("기존");
        u.setUseYn(useYn);
        u.setAuthrtCd(authrtCd);
        return u;
    }
}
