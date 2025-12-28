package com.asg.hb.admin.security;

import com.asg.hb.admin.service.UserLoginAuditService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final UserLoginAuditService loginAuditService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication)
            throws IOException, ServletException {

        String username = authentication.getName();
        HttpSession session = request.getSession(false);
        String sessionId = (session != null) ? session.getId() : null;
        String ip = extractIp(request);
        String userAgent = request.getHeader("User-Agent");

        // ✅ Save audit info
        loginAuditService.createLoginRecord(username, sessionId, ip, userAgent);

        // ✅ Redirect to dashboard or home (make sure it’s not /admin/login!)
        response.sendRedirect(request.getContextPath() + "/dashboard");
    }

    private String extractIp(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0].trim();
    }
}
