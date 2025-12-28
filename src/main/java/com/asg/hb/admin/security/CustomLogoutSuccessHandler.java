package com.asg.hb.admin.security;

import com.asg.hb.admin.service.UserLoginAuditService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomLogoutSuccessHandler implements LogoutSuccessHandler {

    private final UserLoginAuditService loginAuditService;

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
                                Authentication authentication) throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            String sessionId = session.getId();
            loginAuditService.markLogout(sessionId, "LOGOUT");
        } else if (authentication != null) {
            // fallback: username
            loginAuditService.markLogoutByUsername(authentication.getName(), "LOGOUT");
        }
        // proceed to default location (login page)
        response.sendRedirect(request.getContextPath() + "/admin/login?logout"); // adjust to your login path
    }
}
