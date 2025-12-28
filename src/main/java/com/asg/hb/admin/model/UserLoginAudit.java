package com.asg.hb.admin.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "user_login_audit", indexes = {
        @Index(name = "idx_user_login_session", columnList = "session_id"),
        @Index(name = "idx_user_login_username", columnList = "username")
})
public class UserLoginAudit {

    // getters and setters for all fields (generate them in IDE or add Lombok if preferred)
    // ... (omitted for brevity)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", length = 150, nullable = false)
    private String username;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "session_id", length = 150)
    private String sessionId;

    @Column(name = "ip_address", length = 100)
    private String ipAddress;

    @Column(name = "user_agent", length = 1000)
    private String userAgent;

    // new short user agent for easy display
    @Column(name = "user_agent_short", length = 255)
    private String userAgentShort;

    // store local timestamps (application local zone)
    @Column(name = "login_time")
    private LocalDateTime loginTime;

    @Column(name = "logout_time")
    private LocalDateTime logoutTime;

    // numeric duration in seconds (kept for compatibility)
    @Column(name = "duration_seconds")
    private Long durationSeconds;

    // human-friendly duration string HH:mm:ss (new)
    @Column(name = "duration", length = 20)
    private String duration;

    @Column(name = "logout_reason", length = 100)
    private String logoutReason;

    public UserLoginAudit() {}

    public UserLoginAudit(String username, User user, String sessionId, String ipAddress, String userAgent, String userAgentShort, LocalDateTime loginTime) {
        this.username = username;
        this.user = user;
        this.sessionId = sessionId;
        this.ipAddress = ipAddress;
        this.userAgent = userAgent;
        this.userAgentShort = userAgentShort;
        this.loginTime = loginTime;
    }

}
