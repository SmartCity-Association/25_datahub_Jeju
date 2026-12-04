package net.jwsi.datahub.auth.service;

import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.auth.config.LoginPrincipal;
import net.jwsi.datahub.auth.vo.LoginUser;
import net.jwsi.datahub.config.DatahubProperties;

@Component
@RequiredArgsConstructor
public class CurrentUser {
    private final DatahubProperties properties;

    public Optional<LoginUser> get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginPrincipal principal) {
            return Optional.of(principal.getUser());
        }
        return Optional.empty();
    }

    public String id() {
        return get().map(LoginUser::getUserMngNo).orElse(properties.getOperatorId());
    }

    public String authority() {
        return get().map(LoginUser::getAuthrtCd).orElse(LoginUserService.AUTH_OPERATOR);
    }
}
