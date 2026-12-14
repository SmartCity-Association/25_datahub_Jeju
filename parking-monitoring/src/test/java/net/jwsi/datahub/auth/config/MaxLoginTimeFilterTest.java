package net.jwsi.datahub.auth.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;

import jakarta.servlet.http.HttpSession;
import net.jwsi.datahub.auth.vo.LoginUser;

class MaxLoginTimeFilterTest {
    private final MaxLoginTimeFilter filter = new MaxLoginTimeFilter(Duration.ofHours(3));

    private MockHttpSession run(long loginAt) throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SecurityConfig.SESSION_LOGIN_AT, loginAt);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/monitoring");
        request.setSession(session);
        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(request, new MockHttpServletResponse(), chain);
        assertThat(chain.getRequest()).isNotNull();
        return session;
    }

    @Test
    void keepsSessionWithinMaxLoginTime() throws Exception {
        MockHttpSession session = run(System.currentTimeMillis() - Duration.ofMinutes(170).toMillis());
        assertThat(session.isInvalid()).isFalse();
        assertThat(MaxLoginTimeFilter.remainSeconds(session, Duration.ofHours(3))).isBetween(590L, 600L);
    }

    @Test
    void invalidatesSessionAfterMaxLoginTime() throws Exception {
        MockHttpSession session = run(System.currentTimeMillis() - Duration.ofMinutes(181).toMillis());
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void noLoginTimeMeansNoRemain() {
        assertThat(MaxLoginTimeFilter.remainSeconds(new MockHttpSession(), Duration.ofHours(3))).isEqualTo(-1);
        assertThat(MaxLoginTimeFilter.remainSeconds(null, Duration.ofHours(3))).isEqualTo(-1);
    }

    @Test
    void expiredLoginKeepsHistoryNumberForRenewal() throws Exception {
        LoginUser user = new LoginUser();
        user.setUserMngNo("U0003");
        OidcIdToken idToken = new OidcIdToken("t", Instant.now(), Instant.now().plusSeconds(60), Map.of("sub", "s"));
        LoginPrincipal principal = new LoginPrincipal(List.of(), idToken, null, user);
        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(principal, null));
        try {
            MockHttpSession session = new MockHttpSession();
            session.setAttribute(SecurityConfig.SESSION_LOGIN_AT, System.currentTimeMillis() - Duration.ofHours(4).toMillis());
            session.setAttribute(SecurityConfig.SESSION_LOGIN_NO, 9L);
            MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/situation/list");
            request.setSession(session);
            filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

            assertThat(session.isInvalid()).isTrue();
            HttpSession renewed = request.getSession(false);
            assertThat(renewed).isNotSameAs(session);
            assertThat(renewed.getAttribute(SecurityConfig.SESSION_RENEW_NO)).isEqualTo(9L);
            assertThat(renewed.getAttribute(SecurityConfig.SESSION_RENEW_USER)).isEqualTo("U0003");
            assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
