package com.asg.hb.admin.repository;

import com.asg.hb.admin.model.UserLoginAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserLoginAuditRepository extends JpaRepository<UserLoginAudit, Long> {
    Optional<UserLoginAudit> findTopBySessionIdOrderByLoginTimeDesc(String sessionId);
}
