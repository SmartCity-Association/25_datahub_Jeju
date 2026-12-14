package net.jwsi.datahub.auth.config;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.event.EventListener;
import org.springframework.security.web.session.HttpSessionDestroyedEvent;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.auth.service.LoginUserService;

@Component
@RequiredArgsConstructor
public class LoginSessionListener {
    private final LoginUserService loginUserService;
    private final ObjectProvider<TokenRevoker> tokenRevoker;

    @EventListener
    public void onDestroyed(HttpSessionDestroyedEvent event) {
        if (event.getSession().getAttribute(SecurityConfig.SESSION_REFRESH) instanceof String refresh) {
            tokenRevoker.ifAvailable(r -> r.revoke(refresh));
        }
        if (event.getSession().getAttribute(SecurityConfig.SESSION_LOGIN_NO) instanceof Long no) {
            loginUserService.recordLogout(no);
        } else if (event.getSession().getAttribute(SecurityConfig.SESSION_RENEW_NO) instanceof Long renewNo) {
            loginUserService.recordLogout(renewNo);
        }
    }
}
