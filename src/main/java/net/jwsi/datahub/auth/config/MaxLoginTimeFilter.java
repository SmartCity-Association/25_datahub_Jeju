package net.jwsi.datahub.auth.config;

import java.io.IOException;
import java.time.Duration;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

public class MaxLoginTimeFilter extends OncePerRequestFilter {
    private final long maxMillis;

    public MaxLoginTimeFilter(Duration maxLoginTime) {
        this.maxMillis = maxLoginTime.toMillis();
    }

    public static long remainSeconds(HttpSession session, Duration maxLoginTime) {
        if (session != null && session.getAttribute(SecurityConfig.SESSION_LOGIN_AT) instanceof Long at) {
            return Math.max(0, (at + maxLoginTime.toMillis() - System.currentTimeMillis()) / 1000);
        }
        return -1;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(SecurityConfig.SESSION_LOGIN_AT) instanceof Long at
                && System.currentTimeMillis() - at >= maxMillis) {
            Object historyNo = session.getAttribute(SecurityConfig.SESSION_LOGIN_NO);
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userMngNo = authentication != null && authentication.getPrincipal() instanceof LoginPrincipal p
                    ? p.getUser().getUserMngNo() : null;
            session.removeAttribute(SecurityConfig.SESSION_LOGIN_NO);
            session.invalidate();
            SecurityContextHolder.clearContext();
            HttpSession renewed = request.getSession(true);
            if (historyNo instanceof Long no && userMngNo != null) {
                renewed.setAttribute(SecurityConfig.SESSION_RENEW_NO, no);
                renewed.setAttribute(SecurityConfig.SESSION_RENEW_USER, userMngNo);
            }
        }
        chain.doFilter(request, response);
    }
}
