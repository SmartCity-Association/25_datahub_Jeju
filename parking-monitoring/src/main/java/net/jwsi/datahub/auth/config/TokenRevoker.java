package net.jwsi.datahub.auth.config;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.core.OAuth2RefreshToken;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.common.util.Texts;

@Slf4j
public class TokenRevoker {
    private final ClientRegistration registration;
    private final OAuth2AuthorizedClientService clients;
    private final RestClient rest;

    public TokenRevoker(ClientRegistration registration, OAuth2AuthorizedClientService clients) {
        this.registration = registration;
        this.clients = clients;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(3));
        factory.setReadTimeout(Duration.ofSeconds(5));
        this.rest = RestClient.builder().requestFactory(factory).build();
    }

    public String take(String principalName) {
        if (principalName == null) {
            return null;
        }
        String id = registration.getRegistrationId();
        OAuth2AuthorizedClient client = clients.loadAuthorizedClient(id, principalName);
        if (client == null) {
            return null;
        }
        clients.removeAuthorizedClient(id, principalName);
        OAuth2RefreshToken refresh = client.getRefreshToken();
        return refresh == null ? null : refresh.getTokenValue();
    }

    public void revoke(String refreshToken) {
        Object endpoint = registration.getProviderDetails().getConfigurationMetadata().get("revocation_endpoint");
        if (Texts.isBlank(refreshToken) || endpoint == null) {
            return;
        }
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("token", refreshToken);
        form.add("token_type_hint", "refresh_token");
        try {
            rest.post().uri(endpoint.toString())
                    .headers(h -> h.setBasicAuth(encode(registration.getClientId()), encode(registration.getClientSecret())))
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RuntimeException e) {
            log.warn("refresh token 폐기 실패 ({})", e.getClass().getSimpleName());
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
