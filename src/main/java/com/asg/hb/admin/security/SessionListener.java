package com.asg.hb.admin.security;

import com.asg.hb.admin.service.UserLoginAuditService;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SessionListener implements HttpSessionListener, HttpSessionAttributeListener {

    private final UserLoginAuditService loginAuditService;

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        // no-op
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        HttpSession session = se.getSession();
        String sessionId = session != null ? session.getId() : null;
        if (sessionId != null) {
            // session expired or invalidated without logout
            loginAuditService.markLogout(sessionId, "SESSION_EXPIRED");
        }
    }

    // optionally monitor attributes (not required)
    @Override public void attributeAdded(HttpSessionBindingEvent se) {}
    @Override public void attributeRemoved(HttpSessionBindingEvent se) {}
    @Override public void attributeReplaced(HttpSessionBindingEvent se) {}
}
