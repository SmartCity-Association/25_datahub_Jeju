package net.jwsi.datahub.auth.config;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import lombok.extern.slf4j.Slf4j;
import net.jwsi.datahub.auth.service.LoginUserService;
import net.jwsi.datahub.auth.vo.LoginUser;

@Slf4j
public class DhubOidcUserService extends OidcUserService {
    public static final String DENIED = "access_denied";

    private final LoginUserService loginUserService;
    private final DhubRoleClient roleClient;

    public DhubOidcUserService(LoginUserService loginUserService, DhubRoleClient roleClient) {
        this.loginUserService = loginUserService;
        this.roleClient = roleClient;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) {
        OidcUser oidcUser = super.loadUser(userRequest);
        String sub = oidcUser.getSubject();
        if (sub == null || sub.length() > LoginUserService.MAX_USER_ID) {
            throw denied("사용자 식별값을 확인할 수 없습니다.");
        }
        List<String> groups = groups(oidcUser.getClaim("groups"));
        if (!loginUserService.allowed(groups)) {
            LoginUser known = loginUserService.find(sub);
            if (known != null) {
                loginUserService.recordLogin(known.getUserMngNo(), clientIp(), LoginUserService.RESULT_DENIED);
            }
            throw denied("접근이 허용된 그룹의 사용자가 아닙니다.");
        }
        String name = oidcUser.getFullName() != null ? oidcUser.getFullName() : oidcUser.getPreferredUsername();
        Optional<String> type = roleClient == null ? Optional.empty()
                : roleClient.type(userRequest.getAccessToken().getTokenValue());
        String authority = roleClient == null ? null : authorityFor(type);
        LoginUser user;
        try {
            user = loginUserService.login(sub, name, oidcUser.getEmail(), groups, authority);
        } catch (RuntimeException e) {
            throw new OAuth2AuthenticationException(new OAuth2Error("server_error"), "사용자 등록 실패", e);
        }
        if (!"Y".equals(user.getUseYn())) {
            loginUserService.recordLogin(user.getUserMngNo(), clientIp(), LoginUserService.RESULT_DENIED);
            throw denied("사용이 중지된 사용자입니다.");
        }
        log.info("로그인 권한: {} D.Hub2 type={} -> {}", user.getUserMngNo(),
                type.map(t -> "\"" + t + "\"").orElse("조회 실패"), user.getAuthrtCd());
        Set<GrantedAuthority> authorities = new HashSet<>(oidcUser.getAuthorities());
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getAuthrtCd()));
        return new LoginPrincipal(authorities, oidcUser.getIdToken(), oidcUser.getUserInfo(), user);
    }

    static String authorityFor(Optional<String> dhubType) {
        return dhubType.map(LoginUserService::authorityOf).orElse(LoginUserService.AUTH_OPERATOR);
    }

    static String clientIp() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            return attrs.getRequest().getRemoteAddr();
        }
        return null;
    }

    private static List<String> groups(Object claim) {
        if (claim instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        if (claim instanceof String s && !s.isBlank()) {
            return List.of(s);
        }
        return List.of();
    }

    private static OAuth2AuthenticationException denied(String message) {
        return new OAuth2AuthenticationException(new OAuth2Error(DENIED, message, null), message);
    }
}
