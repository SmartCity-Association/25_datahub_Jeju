package net.jwsi.datahub.auth.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import net.jwsi.datahub.auth.service.LoginUserService;

class DhubOidcUserServiceTest {

    @Test
    void failedRoleLookupFallsBackToOperator() {
        assertThat(DhubOidcUserService.authorityFor(Optional.empty())).isEqualTo(LoginUserService.AUTH_OPERATOR);
    }

    @Test
    void lookedUpTypeDecidesAuthority() {
        assertThat(DhubOidcUserService.authorityFor(Optional.of("admin"))).isEqualTo(LoginUserService.AUTH_ADMIN);
        assertThat(DhubOidcUserService.authorityFor(Optional.of("manager"))).isEqualTo(LoginUserService.AUTH_MANAGER);
        assertThat(DhubOidcUserService.authorityFor(Optional.of(""))).isEqualTo(LoginUserService.AUTH_OPERATOR);
    }
}
