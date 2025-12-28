package com.asg.hb.admin.service;

import com.asg.hb.admin.model.User;
import com.asg.hb.admin.model.UserLoginAudit;
import com.asg.hb.admin.repository.UserLoginAuditRepository;
import com.asg.hb.admin.repository.UserRepository;
import com.asg.hb.common.util.AuditUtils;
import jakarta.transaction.Transactional;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserLoginAuditService {

    private final UserLoginAuditRepository auditRepository;
    private final UserRepository userRepository;

    /**
     * Create a login record. Prefer calling method that supplies HttpServletRequest
     * so we can use headers to normalize IP.
     */
    @Transactional
    public UserLoginAudit createLoginRecord(String username, String sessionId, String ipAddress, String userAgent, HttpServletRequest request) {
        User user = userRepository.findByUsername(username).orElse(null);

        // Normalize IP: prefer X-Forwarded-For header
        String xf = request != null ? request.getHeader("X-Forwarded-For") : null;
        String normalizedIp = AuditUtils.normalizeIp(xf, ipAddress);

        // Local login time (Asia/Dhaka)
        LocalDateTime loginLocal = AuditUtils.nowLocal();

        // Short user-agent
        String uaShort = AuditUtils.shortUserAgent(userAgent);

        UserLoginAudit audit = new UserLoginAudit();
        audit.setUsername(username);
        audit.setUser(user);
        audit.setSessionId(sessionId);
        audit.setIpAddress(normalizedIp);
        audit.setUserAgent(userAgent);
        audit.setUserAgentShort(uaShort);
        audit.setLoginTime(loginLocal);

        return auditRepository.save(audit);
    }

    // overload when HttpServletRequest not available
    @Transactional
    public UserLoginAudit createLoginRecord(String username, String sessionId, String ipAddress, String userAgent) {
        return createLoginRecord(username, sessionId, ipAddress, userAgent, null);
    }

    @Transactional
    public void markLogout(String sessionId, String reason) {
        Optional<UserLoginAudit> opt = auditRepository.findTopBySessionIdOrderByLoginTimeDesc(sessionId);
        if (opt.isPresent()) {
            UserLoginAudit audit = opt.get();
            if (audit.getLogoutTime() == null) {
                LocalDateTime nowLocal = AuditUtils.nowLocal();
                audit.setLogoutTime(nowLocal);
                if (audit.getLoginTime() != null) {
                    long secs = Duration.between(audit.getLoginTime(), nowLocal).getSeconds();
                    audit.setDurationSeconds(secs);
                    audit.setDuration(AuditUtils.formatSecondsToHMS(secs));
                }
                audit.setLogoutReason(reason);
                auditRepository.save(audit);
            }
        }
    }

    @Transactional
    public void markLogoutByUsername(String username, String reason) {
        Optional<UserLoginAudit> opt = auditRepository.findAll().stream()
                .filter(a -> a.getUsername().equals(username) && a.getLogoutTime() == null)
                .findFirst();
        if (opt.isPresent()) {
            UserLoginAudit audit = opt.get();
            LocalDateTime nowLocal = AuditUtils.nowLocal();
            audit.setLogoutTime(nowLocal);
            if (audit.getLoginTime() != null) {
                long secs = Duration.between(audit.getLoginTime(), nowLocal).getSeconds();
                audit.setDurationSeconds(secs);
                audit.setDuration(AuditUtils.formatSecondsToHMS(secs));
            }
            audit.setLogoutReason(reason);
            auditRepository.save(audit);
        }
    }
}
