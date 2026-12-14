package net.jwsi.datahub.web;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.WebAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;
import net.jwsi.datahub.auth.config.DhubOidcUserService;
import net.jwsi.datahub.config.DatahubProperties;

@Controller
public class LoginController {
    private final DatahubProperties properties;

    public LoginController(DatahubProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/login")
    public String login() {
        return "redirect:/monitoring";
    }

    static String localized(String description) {
        String d = description.toLowerCase();
        if (d.contains("not registered")) {
            return "D.Hub2에 등록되지 않은 사용자입니다. D.Hub2 관리자에게 사용자 등록을 요청하십시오.";
        }
        if (d.contains("inactive")) {
            return "D.Hub2에서 사용이 중지된 사용자입니다.";
        }
        return description;
    }

    @GetMapping("/login-error")
    public String loginError(HttpSession session, Model model) {
        Object error = session.getAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);
        session.removeAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);
        String message = "로그인을 처리하지 못했습니다. 잠시 후 다시 시도하십시오.";
        if (error instanceof OAuth2AuthenticationException e
                && DhubOidcUserService.DENIED.equals(e.getError().getErrorCode())
                && e.getError().getDescription() != null) {
            message = localized(e.getError().getDescription());
        }
        model.addAttribute("message", message);
        model.addAttribute("retryUrl", "/oauth2/authorization/" + properties.getAuth().getRegistrationId());
        return "login-error";
    }
}
