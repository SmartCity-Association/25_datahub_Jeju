package net.jwsi.datahub.auth.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.AuthorizationGrantType;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

class DhubRoleClientTest {
    private HttpServer server;
    private final AtomicReference<String> tokenBody = new AtomicReference<>();
    private final AtomicReference<String> tokenAuth = new AtomicReference<>();
    private final AtomicReference<String> meAuth = new AtomicReference<>();
    private final AtomicReference<String> meResponse = new AtomicReference<>("{\"type\":\"manager\"}");
    private final AtomicReference<Integer> meStatus = new AtomicReference<>(200);

    @BeforeEach
    void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/token", ex -> {
            tokenAuth.set(ex.getRequestHeaders().getFirst("Authorization"));
            tokenBody.set(URLDecoder.decode(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8),
                    StandardCharsets.UTF_8));
            json(ex, 200, "{\"access_token\":\"api-token\",\"token_type\":\"Bearer\",\"expires_in\":600}");
        });
        server.createContext("/api/v1/auth/me", ex -> {
            meAuth.set(ex.getRequestHeaders().getFirst("Authorization"));
            json(ex, meStatus.get(), meResponse.get());
        });
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private static void json(HttpExchange ex, int status, String body) throws java.io.IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(status, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }

    private DhubRoleClient client() {
        String base = "http://127.0.0.1:" + server.getAddress().getPort();
        ClientRegistration registration = ClientRegistration.withRegistrationId("dhub2")
                .clientId("parking-web")
                .clientSecret("s+e/c=")
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("{baseUrl}/monitoring")
                .authorizationUri(base + "/authorize")
                .tokenUri(base + "/token")
                .build();
        return new DhubRoleClient(registration, base + "/", "dhub2-manager");
    }

    @Test
    void exchangesLoginTokenAndReadsType() {
        assertThat(client().type("login-token")).contains("manager");
        assertThat(tokenBody.get()).contains("grant_type=" + DhubRoleClient.TOKEN_EXCHANGE)
                .contains("subject_token=login-token")
                .contains("subject_token_type=" + DhubRoleClient.ACCESS_TOKEN_TYPE)
                .contains("audience=dhub2-manager");
        assertThat(tokenAuth.get()).startsWith("Basic ");
        assertThat(meAuth.get()).isEqualTo("Bearer api-token");
    }

    @Test
    void readsTypeInsideDataAndTreatsMissingAsGeneralUser() {
        meResponse.set("{\"data\":{\"type\":\"admin\"}}");
        assertThat(client().type("t")).contains("admin");
        meResponse.set("{\"type\":null}");
        assertThat(client().type("t")).contains("");
    }

    @Test
    void failureReturnsEmpty() {
        meStatus.set(401);
        meResponse.set("{\"detail\":\"Unauthorized\"}");
        assertThat(client().type("t")).isEmpty();
    }
}
