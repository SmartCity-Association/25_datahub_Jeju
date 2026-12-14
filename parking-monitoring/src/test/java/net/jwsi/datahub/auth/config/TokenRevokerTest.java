package net.jwsi.datahub.auth.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.oauth2.client.InMemoryOAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;

import com.sun.net.httpserver.HttpServer;

class TokenRevokerTest {
    private HttpServer server;
    private final AtomicReference<String> auth = new AtomicReference<>();
    private final AtomicReference<String> body = new AtomicReference<>();

    @BeforeEach
    void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/revoke", ex -> {
            auth.set(ex.getRequestHeaders().getFirst("Authorization"));
            body.set(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            ex.sendResponseHeaders(200, -1);
            ex.close();
        });
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    @Test
    void eachLoginKeepsItsOwnRefreshTokenAndRevokesOnlyThatOne() {
        String base = "http://127.0.0.1:" + server.getAddress().getPort();
        ClientRegistration registration = ClientRegistration.withRegistrationId("dhub2")
                .clientId("parking-web").clientSecret("s+cr/t")
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/monitoring").authorizationUri(base + "/authorize").tokenUri(base + "/token")
                .providerConfigurationMetadata(Map.of("revocation_endpoint", base + "/revoke")).build();
        InMemoryOAuth2AuthorizedClientService clients = new InMemoryOAuth2AuthorizedClientService(
                new InMemoryClientRegistrationRepository(registration));
        OAuth2AccessToken access = new OAuth2AccessToken(OAuth2AccessToken.TokenType.BEARER, "a",
                Instant.now(), Instant.now().plusSeconds(900));
        clients.saveAuthorizedClient(new OAuth2AuthorizedClient(registration, "user.1", access,
                new OAuth2RefreshToken("refresh-1", Instant.now())), new TestingAuthenticationToken("user.1", null));

        TokenRevoker revoker = new TokenRevoker(registration, clients);
        String first = revoker.take("user.1");
        clients.saveAuthorizedClient(new OAuth2AuthorizedClient(registration, "user.1", access,
                new OAuth2RefreshToken("refresh-2", Instant.now())), new TestingAuthenticationToken("user.1", null));
        String second = revoker.take("user.1");

        assertThat(first).isEqualTo("refresh-1");
        assertThat(second).isEqualTo("refresh-2");

        revoker.revoke(first);

        assertThat(body.get()).isEqualTo("token=refresh-1&token_type_hint=refresh_token");
        String expected = Base64.getEncoder().encodeToString("parking-web:s%2Bcr%2Ft".getBytes(StandardCharsets.UTF_8));
        assertThat(auth.get()).isEqualTo("Basic " + expected);
        assertThat((Object) clients.loadAuthorizedClient("dhub2", "user.1")).isNull();
    }
}
