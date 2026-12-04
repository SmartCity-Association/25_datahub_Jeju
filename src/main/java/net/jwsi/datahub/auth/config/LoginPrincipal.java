package net.jwsi.datahub.auth.config;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.IdTokenClaimNames;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;

import net.jwsi.datahub.auth.vo.LoginUser;

public class LoginPrincipal extends DefaultOidcUser {
    private final LoginUser user;

    public LoginPrincipal(Collection<? extends GrantedAuthority> authorities, OidcIdToken idToken,
            OidcUserInfo userInfo, LoginUser user) {
        super(authorities, idToken, userInfo, IdTokenClaimNames.SUB);
        this.user = user;
    }

    public LoginUser getUser() {
        return user;
    }
}
