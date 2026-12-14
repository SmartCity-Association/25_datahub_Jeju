package net.jwsi.datahub.auth.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.jwt.Jwt;

class SecurityConfigTest {

    private static final ClientRegistration REGISTRATION = ClientRegistration.withRegistrationId("dhub2")
            .clientId("parking-web")
            .clientSecret("secret")
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .redirectUri("{baseUrl}/monitoring")
            .authorizationUri("https://192.0.2.27:30001/authorize")
            .tokenUri("https://192.0.2.27:30001/token")
            .issuerUri("https://192.0.2.27:30001")
            .build();

    private static Jwt idToken(Instant issuedAt, String audience) {
        return Jwt.withTokenValue("t")
                .header("alg", "RS256")
                .issuer("https://192.0.2.27:30001")
                .subject("user.1")
                .audience(List.of(audience))
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plus(Duration.ofHours(1)))
                .build();
    }

    @Test
    void idTokenFromAheadClockAcceptedWithinSkew() {
        Jwt ahead = idToken(Instant.now().plus(Duration.ofMinutes(18)), "parking-web");
        assertThat(SecurityConfig.idTokenValidator(REGISTRATION, Duration.ofMinutes(30)).validate(ahead).hasErrors())
                .isFalse();
        assertThat(SecurityConfig.idTokenValidator(REGISTRATION, Duration.ofMinutes(1)).validate(ahead).hasErrors())
                .isTrue();
    }

    @Test
    void idTokenBeyondSkewOrForOtherClientRejected() {
        Jwt farAhead = idToken(Instant.now().plus(Duration.ofMinutes(45)), "parking-web");
        assertThat(SecurityConfig.idTokenValidator(REGISTRATION, Duration.ofMinutes(30)).validate(farAhead).hasErrors())
                .isTrue();

        Jwt otherClient = idToken(Instant.now(), "other-app");
        assertThat(SecurityConfig.idTokenValidator(REGISTRATION, Duration.ofMinutes(30)).validate(otherClient).hasErrors())
                .isTrue();
    }

    @Test
    void callbackPathFromTemplateAndAbsoluteUrl() {
        assertThat(SecurityConfig.callbackPath("{baseUrl}/monitoring")).isEqualTo("/monitoring");
        assertThat(SecurityConfig.callbackPath("https://10.0.0.5:8443/monitoring")).isEqualTo("/monitoring");
        assertThat(SecurityConfig.callbackPath("http://localhost:8090/login?x=1")).isEqualTo("/login");
        assertThat(SecurityConfig.callbackPath("https://10.0.0.5:8443")).isEqualTo("/");
    }

    @Test
    void onlyAuthorizationResponseIsCallback() {
        MockHttpServletRequest page = new MockHttpServletRequest("GET", "/monitoring");
        assertThat(SecurityConfig.authorizationResponse(page)).isFalse();

        MockHttpServletRequest code = new MockHttpServletRequest("GET", "/monitoring");
        code.setParameter("code", "c");
        code.setParameter("state", "s");
        assertThat(SecurityConfig.authorizationResponse(code)).isTrue();

        MockHttpServletRequest error = new MockHttpServletRequest("GET", "/monitoring");
        error.setParameter("error", "access_denied");
        error.setParameter("state", "s");
        assertThat(SecurityConfig.authorizationResponse(error)).isTrue();

        MockHttpServletRequest noState = new MockHttpServletRequest("GET", "/monitoring");
        noState.setParameter("code", "c");
        assertThat(SecurityConfig.authorizationResponse(noState)).isFalse();
    }
}
