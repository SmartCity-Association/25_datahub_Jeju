package net.jwsi.datahub.auth.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;

class DhubBrowserHostsTest {
    private static final String ISSUER = "https://192.0.2.27:30001";
    private static final String LOGOUT = "https://192.0.2.27:30001/logout?id_token_hint=a.b.c"
            + "&post_logout_redirect_uri=https://192.0.2.27:30000/login";

    private static MockHttpServletRequest from(String host) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/oauth2/authorization/dhub2");
        request.setServerName(host);
        return request;
    }

    @Test
    void sameHostShortForm() {
        DhubBrowserHosts hosts = new DhubBrowserHosts(ISSUER, "203.0.113.16");

        assertThat(hosts.rewrite(from("203.0.113.16"), LOGOUT)).isEqualTo(
                "https://203.0.113.16:30001/logout?id_token_hint=a.b.c&post_logout_redirect_uri=https://203.0.113.16:30000/login");
        assertThat(hosts.rewrite(from("192.0.2.17"), LOGOUT)).isEqualTo(LOGOUT);
    }

    @Test
    void differentHostsAndEmpty() {
        DhubBrowserHosts hosts = new DhubBrowserHosts(ISSUER, " 203.0.113.20=203.0.113.16 , 198.51.100.5 ");

        assertThat(hosts.rewrite(from("203.0.113.20"), ISSUER + "/authorize")).isEqualTo("https://203.0.113.16:30001/authorize");
        assertThat(hosts.rewrite(from("198.51.100.5"), ISSUER + "/authorize")).isEqualTo("https://198.51.100.5:30001/authorize");
        assertThat(new DhubBrowserHosts(ISSUER, "").rewrite(from("203.0.113.20"), LOGOUT)).isEqualTo(LOGOUT);
        assertThat(hosts.rewrite(from("203.0.113.20"), "https://192.0.2.170:30001/x")).isEqualTo("https://192.0.2.170:30001/x");
    }

    @Test
    void authorizationRequestKeepsParametersAndRedirect() {
        OAuth2AuthorizationRequest original = OAuth2AuthorizationRequest.authorizationCode()
                .authorizationUri(ISSUER + "/authorize")
                .clientId("parking-web")
                .redirectUri("https://203.0.113.16:8090/monitoring")
                .state("s1")
                .build();
        OAuth2AuthorizationRequestResolver resolver = new DhubBrowserHosts(ISSUER, "203.0.113.16")
                .wrap(new OAuth2AuthorizationRequestResolver() {
                    @Override
                    public OAuth2AuthorizationRequest resolve(jakarta.servlet.http.HttpServletRequest request) {
                        return original;
                    }

                    @Override
                    public OAuth2AuthorizationRequest resolve(jakarta.servlet.http.HttpServletRequest request, String id) {
                        return original;
                    }
                });

        OAuth2AuthorizationRequest nat = resolver.resolve(from("203.0.113.16"));
        assertThat(nat.getAuthorizationRequestUri()).isEqualTo(original.getAuthorizationRequestUri()
                .replace("https://192.0.2.27:30001", "https://203.0.113.16:30001"));
        assertThat(nat.getState()).isEqualTo("s1");
        assertThat(nat.getRedirectUri()).isEqualTo("https://203.0.113.16:8090/monitoring");
        assertThat(resolver.resolve(from("192.0.2.17"))).isSameAs(original);
    }
}
