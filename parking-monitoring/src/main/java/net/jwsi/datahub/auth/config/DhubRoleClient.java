package net.jwsi.datahub.auth.config;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.fasterxml.jackson.databind.JsonNode;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DhubRoleClient {
    static final String TOKEN_EXCHANGE = "urn:ietf:params:oauth:grant-type:token-exchange";
    static final String ACCESS_TOKEN_TYPE = "urn:ietf:params:oauth:token-type:access_token";

    private final ClientRegistration registration;
    private final String meUri;
    private final String audience;
    private final RestClient rest;

    public DhubRoleClient(ClientRegistration registration, String apiBase, String audience) {
        this.registration = registration;
        this.meUri = apiBase.replaceAll("/+$", "") + "/api/v1/auth/me";
        this.audience = audience;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.rest = RestClient.builder().requestFactory(factory).build();
    }

    public Optional<String> type(String accessToken) {
        try {
            String apiToken = exchange(accessToken);
            JsonNode me = rest.get().uri(meUri).headers(h -> h.setBearerAuth(apiToken)).retrieve().body(JsonNode.class);
            JsonNode type = me == null ? null : me.has("type") ? me.get("type") : me.path("data").get("type");
            return Optional.of(type == null || type.isNull() ? "" : type.asText(""));
        } catch (RuntimeException e) {
            log.warn("D.Hub2 사용자 권한 조회 실패 ({}{})", e.getClass().getSimpleName(),
                    e instanceof RestClientResponseException r ? " " + r.getStatusCode().value() : "");
            return Optional.empty();
        }
    }

    private String exchange(String accessToken) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", TOKEN_EXCHANGE);
        form.add("subject_token", accessToken);
        form.add("subject_token_type", ACCESS_TOKEN_TYPE);
        form.add("audience", audience);
        JsonNode token = rest.post().uri(registration.getProviderDetails().getTokenUri())
                .headers(h -> h.setBasicAuth(encode(registration.getClientId()), encode(registration.getClientSecret())))
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(JsonNode.class);
        if (token == null || !token.hasNonNull("access_token")) {
            throw new IllegalStateException("토큰 교환 응답에 access_token 없음");
        }
        return token.get("access_token").asText();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
