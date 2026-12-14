package net.jwsi.datahub.auth.config;

import java.time.Duration;
import java.util.Map;

import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.ObjectPostProcessor;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.InMemoryOAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.oidc.authentication.OidcIdTokenDecoderFactory;
import org.springframework.security.oauth2.client.oidc.authentication.OidcIdTokenValidator;
import org.springframework.security.oauth2.client.oidc.web.logout.OidcClientInitiatedLogoutSuccessHandler;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2LoginAuthenticationFilter;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestCustomizers;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.oidc.IdTokenClaimNames;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoderFactory;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.session.HttpSessionEventPublisher;
import org.springframework.security.web.util.matcher.AndRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.auth.service.LoginUserService;
import net.jwsi.datahub.common.util.Texts;
import net.jwsi.datahub.config.DatahubProperties;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    public static final String SESSION_LOGIN_NO = "DH_LOGIN_HISTORY_NO";
    public static final String SESSION_LOGIN_AT = "DH_LOGIN_AT";
    public static final String SESSION_RENEW_NO = "DH_RENEW_HISTORY_NO";
    public static final String SESSION_RENEW_USER = "DH_RENEW_USER";
    public static final String SESSION_REFRESH = "DH_REFRESH_TOKEN";
    static final String DEFAULT_REDIRECT = "{baseUrl}/monitoring";
    static final String[] PUBLIC = { "/css/**", "/js/**", "/vendor/**", "/favicon.ico", "/error", "/login", "/login-error" };

    static String or(String value, String fallback) {
        return Texts.isBlank(value) ? fallback : value.trim();
    }

    static String callbackPath(String redirectUri) {
        String path = redirectUri.replaceFirst("^(\\{baseUrl\\}|[A-Za-z][A-Za-z0-9+.-]*://[^/]*)", "")
                .replaceFirst("[?#].*$", "");
        return Texts.isBlank(path) ? "/" : path;
    }

    static OAuth2TokenValidator<Jwt> idTokenValidator(ClientRegistration registration, Duration clockSkew) {
        OidcIdTokenValidator oidc = new OidcIdTokenValidator(registration);
        oidc.setClockSkew(clockSkew);
        return new DelegatingOAuth2TokenValidator<>(new JwtTimestampValidator(clockSkew), oidc);
    }

    static boolean authorizationResponse(HttpServletRequest request) {
        return !Texts.isBlank(request.getParameter("state"))
                && (!Texts.isBlank(request.getParameter("code")) || !Texts.isBlank(request.getParameter("error")));
    }

    static void common(HttpSecurity http) throws Exception {
        http.csrf(Customizer.withDefaults());
        http.headers(h -> h.frameOptions(f -> f.sameOrigin()).httpStrictTransportSecurity(t -> t.disable()));
        AccessDeniedHandlerImpl denied = new AccessDeniedHandlerImpl();
        http.exceptionHandling(e -> e.accessDeniedHandler((request, response, ex) -> {
            if (ex instanceof CsrfException && !request.getRequestURI().startsWith(request.getContextPath() + "/api/")) {
                response.sendRedirect(request.getContextPath() + "/monitoring");
            } else {
                denied.handle(request, response, ex);
            }
        }));
    }

    @Bean
    HttpSessionEventPublisher httpSessionEventPublisher() {
        return new HttpSessionEventPublisher();
    }

    @Bean
    @ConditionalOnProperty(prefix = "datahub.auth", name = "enabled", havingValue = "false", matchIfMissing = true)
    SecurityFilterChain openFilterChain(HttpSecurity http) throws Exception {
        LoggerFactory.getLogger(SecurityConfig.class)
                .warn("AUTH_ENABLED=false: 로그인 없이 모든 화면과 API 가 열려 있습니다. 운영 서버는 set-login.sh 로 로그인을 켜십시오.");
        http.authorizeHttpRequests(a -> a.anyRequest().permitAll());
        common(http);
        return http.build();
    }

    @Slf4j
    @Configuration
    @ConditionalOnProperty(prefix = "datahub.auth", name = "enabled", havingValue = "true")
    static class LoginConfig {
        private final DatahubProperties.Auth auth;

        LoginConfig(DatahubProperties properties) {
            this.auth = properties.getAuth();
        }

        @Bean
        ClientRegistrationRepository clientRegistrationRepository() {
            if (Texts.isBlank(auth.getIssuerUri()) || Texts.isBlank(auth.getClientId())
                    || Texts.isBlank(auth.getClientSecret())) {
                throw new IllegalStateException(
                        "AUTH_ENABLED=true 이면 DHUB2_ISSUER_URI, DHUB2_CLIENT_ID, DHUB2_CLIENT_SECRET 값이 필요합니다.");
            }
            if (auth.getAllowedGroups() == null || auth.getAllowedGroups().stream().allMatch(Texts::isBlank)) {
                log.info("AUTH_ALLOWED_GROUPS 미설정: DHub2 에서 로그인을 허용한 사용자는 모두 접속합니다.");
            }
            String issuer = auth.getIssuerUri().trim();
            String base = issuer.replaceAll("/+$", "");
            ClientRegistration registration = ClientRegistration.withRegistrationId(auth.getRegistrationId())
                    .clientName("DHub2")
                    .clientId(auth.getClientId())
                    .clientSecret(auth.getClientSecret())
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                    .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                    .redirectUri(or(auth.getRedirectUri(), DEFAULT_REDIRECT))
                    .scope(auth.getScopes())
                    .authorizationUri(base + "/authorize")
                    .tokenUri(base + "/token")
                    .userInfoUri(base + "/userinfo")
                    .userNameAttributeName(IdTokenClaimNames.SUB)
                    .jwkSetUri(base + "/.well-known/jwks.json")
                    .issuerUri(issuer)
                    .providerConfigurationMetadata(Map.of("end_session_endpoint", base + "/logout", "revocation_endpoint", base + "/revoke"))
                    .build();
            return new InMemoryClientRegistrationRepository(registration);
        }

        @Bean
        JwtDecoderFactory<ClientRegistration> idTokenDecoderFactory() {
            OidcIdTokenDecoderFactory factory = new OidcIdTokenDecoderFactory();
            factory.setJwtValidatorFactory(registration -> idTokenValidator(registration, auth.getClockSkew()));
            return factory;
        }

        @Bean
        OAuth2AuthorizedClientService authorizedClientService(ClientRegistrationRepository repository) {
            return new InMemoryOAuth2AuthorizedClientService(repository);
        }

        @Bean
        TokenRevoker tokenRevoker(ClientRegistrationRepository repository, OAuth2AuthorizedClientService clients) {
            return new TokenRevoker(repository.findByRegistrationId(auth.getRegistrationId()), clients);
        }

        @Bean
        SecurityFilterChain loginFilterChain(HttpSecurity http, ClientRegistrationRepository repository,
                LoginUserService loginUserService, TokenRevoker tokenRevoker) throws Exception {
            DefaultOAuth2AuthorizationRequestResolver resolver = new DefaultOAuth2AuthorizationRequestResolver(
                    repository, "/oauth2/authorization");
            resolver.setAuthorizationRequestCustomizer(OAuth2AuthorizationRequestCustomizers.withPkce());
            DhubBrowserHosts browserHosts = new DhubBrowserHosts(auth.getIssuerUri(), auth.getBrowserHosts());
            if (!browserHosts.hosts().isEmpty()) {
                log.info("DHub2 브라우저 주소 변환 (우리 접속 주소=DHub2 주소): {}", browserHosts.hosts());
            }

            String callback = callbackPath(or(auth.getRedirectUri(), DEFAULT_REDIRECT));
            RequestMatcher callbackMatcher = new AndRequestMatcher(
                    PathPatternRequestMatcher.withDefaults().matcher(callback), SecurityConfig::authorizationResponse);

            ClientRegistration registration = repository.findByRegistrationId(auth.getRegistrationId());
            DhubRoleClient roleClient = new DhubRoleClient(registration,
                    or(auth.getApiUri(), registration.getProviderDetails().getIssuerUri()), auth.getApiAudience());
            SimpleUrlAuthenticationFailureHandler failure = new SimpleUrlAuthenticationFailureHandler("/login-error");
            HttpSessionRequestCache requestCache = new HttpSessionRequestCache();
            requestCache.setMatchingRequestParameterName(null);
            requestCache.setRequestMatcher(new AndRequestMatcher(
                    PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, "/**"),
                    new NegatedRequestMatcher(PathPatternRequestMatcher.withDefaults().matcher("/api/**"))));
            SavedRequestAwareAuthenticationSuccessHandler target = new SavedRequestAwareAuthenticationSuccessHandler();
            target.setDefaultTargetUrl("/monitoring");
            target.setRequestCache(requestCache);

            OidcClientInitiatedLogoutSuccessHandler logoutSuccess = new OidcClientInitiatedLogoutSuccessHandler(
                    repository) {
                @Override
                protected String determineTargetUrl(HttpServletRequest request, HttpServletResponse response,
                        Authentication authentication) {
                    return browserHosts.rewrite(request, super.determineTargetUrl(request, response, authentication));
                }
            };
            logoutSuccess.setPostLogoutRedirectUri(or(auth.getPostLogoutRedirectUri(), "{baseUrl}/login"));

            http.addFilterBefore(new MaxLoginTimeFilter(auth.getMaxLoginTime()), AnonymousAuthenticationFilter.class);
            http.authorizeHttpRequests(a -> a.requestMatchers(PUBLIC).permitAll().anyRequest().authenticated())
                    .requestCache(c -> c.requestCache(requestCache))
                    .oauth2Login(o -> o
                            .loginPage("/oauth2/authorization/" + auth.getRegistrationId())
                            .authorizationEndpoint(e -> e.authorizationRequestResolver(browserHosts.wrap(resolver)))
                            .redirectionEndpoint(r -> r.baseUri(callback))
                            .withObjectPostProcessor(new ObjectPostProcessor<OAuth2LoginAuthenticationFilter>() {
                                @Override
                                public <O extends OAuth2LoginAuthenticationFilter> O postProcess(O filter) {
                                    filter.setRequiresAuthenticationRequestMatcher(callbackMatcher);
                                    return filter;
                                }
                            })
                            .userInfoEndpoint(u -> u.oidcUserService(new DhubOidcUserService(loginUserService, roleClient)))
                            .successHandler((request, response, authentication) -> {
                                HttpSession session = request.getSession();
                                Long renewNo = session.getAttribute(SESSION_RENEW_NO) instanceof Long n ? n : null;
                                Object renewUser = session.getAttribute(SESSION_RENEW_USER);
                                session.removeAttribute(SESSION_RENEW_NO);
                                session.removeAttribute(SESSION_RENEW_USER);
                                Object previous = session.getAttribute(SESSION_REFRESH);
                                session.setAttribute(SESSION_REFRESH, tokenRevoker.take(authentication.getName()));
                                if (authentication.getPrincipal() instanceof LoginPrincipal principal) {
                                    String userMngNo = principal.getUser().getUserMngNo();
                                    Long no = renewNo;
                                    if (renewNo == null || !userMngNo.equals(renewUser)) {
                                        loginUserService.recordLogout(renewNo);
                                        no = loginUserService.recordLogin(userMngNo, request.getRemoteAddr(),
                                                LoginUserService.RESULT_SUCCESS);
                                    }
                                    session.setAttribute(SESSION_LOGIN_NO, no);
                                    session.setAttribute(SESSION_LOGIN_AT, System.currentTimeMillis());
                                }
                                target.onAuthenticationSuccess(request, response, authentication);
                                if (previous instanceof String token) {
                                    tokenRevoker.revoke(token);
                                }
                            })
                            .failureHandler((request, response, exception) -> {
                                log.warn("로그인 실패: {}", Texts.singleLine(exception.getMessage(), 300));
                                HttpSession session = request.getSession(false);
                                if (session != null && session.getAttribute(SESSION_RENEW_NO) instanceof Long renewNo) {
                                    session.removeAttribute(SESSION_RENEW_NO);
                                    session.removeAttribute(SESSION_RENEW_USER);
                                    loginUserService.recordLogout(renewNo);
                                }
                                failure.onAuthenticationFailure(request, response, exception);
                            }))
                    .logout(l -> l
                            .logoutUrl("/logout")
                            .logoutSuccessHandler(logoutSuccess))
                    .exceptionHandling(e -> e.defaultAuthenticationEntryPointFor(
                            new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),
                            PathPatternRequestMatcher.withDefaults().matcher("/api/**")));
            common(http);
            return http.build();
        }
    }
}
