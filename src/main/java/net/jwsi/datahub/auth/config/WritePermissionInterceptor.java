package net.jwsi.datahub.auth.config;

import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import net.jwsi.datahub.auth.service.RequireWrite;
import net.jwsi.datahub.auth.service.WritePermission;

@Component
@RequiredArgsConstructor
public class WritePermissionInterceptor implements HandlerInterceptor {
    private final WritePermission writePermission;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (handler instanceof HandlerMethod method) {
            RequireWrite required = method.getMethodAnnotation(RequireWrite.class);
            if (required != null) {
                writePermission.require(required.value());
            }
        }
        return true;
    }
}
