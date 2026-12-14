package net.jwsi.datahub.auth.config;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;

import jakarta.servlet.http.HttpServletRequest;
import net.jwsi.datahub.common.util.Texts;

final class DhubBrowserHosts {
    private final Pattern dhubHost;
    private final Map<String, String> hosts = new LinkedHashMap<>();

    DhubBrowserHosts(String issuer, String spec) {
        String host = URI.create(issuer.trim()).getHost();
        this.dhubHost = Pattern.compile("(?<=//)" + Pattern.quote(host) + "(?=[:/?#]|$)", Pattern.CASE_INSENSITIVE);
        if (Texts.isBlank(spec)) {
            return;
        }
        for (String entry : spec.split(",")) {
            String e = entry.trim();
            if (e.isEmpty()) {
                continue;
            }
            int i = e.indexOf('=');
            String from = (i < 0 ? e : e.substring(0, i)).trim();
            String to = (i < 0 ? e : e.substring(i + 1)).trim();
            if (!from.isEmpty() && !to.isEmpty()) {
                hosts.put(from.toLowerCase(Locale.ROOT), to);
            }
        }
    }

    Map<String, String> hosts() {
        return hosts;
    }

    String rewrite(HttpServletRequest request, String url) {
        String to = url == null || request.getServerName() == null ? null
                : hosts.get(request.getServerName().toLowerCase(Locale.ROOT));
        return to == null ? url : dhubHost.matcher(url).replaceAll(Matcher.quoteReplacement(to));
    }

    OAuth2AuthorizationRequestResolver wrap(OAuth2AuthorizationRequestResolver resolver) {
        return new OAuth2AuthorizationRequestResolver() {
            @Override
            public OAuth2AuthorizationRequest resolve(HttpServletRequest request) {
                return toBrowser(request, resolver.resolve(request));
            }

            @Override
            public OAuth2AuthorizationRequest resolve(HttpServletRequest request, String registrationId) {
                return toBrowser(request, resolver.resolve(request, registrationId));
            }
        };
    }

    private OAuth2AuthorizationRequest toBrowser(HttpServletRequest request, OAuth2AuthorizationRequest authorization) {
        if (authorization == null) {
            return null;
        }
        String uri = rewrite(request, authorization.getAuthorizationRequestUri());
        if (uri.equals(authorization.getAuthorizationRequestUri())) {
            return authorization;
        }
        return OAuth2AuthorizationRequest.from(authorization)
                .authorizationUri(rewrite(request, authorization.getAuthorizationUri()))
                .authorizationRequestUri(uri)
                .build();
    }
}
