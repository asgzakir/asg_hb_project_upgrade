package com.asg.hb.common.util;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@MappedSuperclass
@Data
@NoArgsConstructor
@AllArgsConstructor
public abstract class BaseAuditEntity {

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_date")
    private LocalDateTime createdDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "approved_status", length = 20)
    private ApprovalStatus approvedStatus = ApprovalStatus.PROGRESS;

    @Column(name = "approved_date")
    private LocalDateTime approvedDate;

    @Column(name = "approved_by")
    private Long approvedBy;

    @Column(nullable = false)
    private Boolean status = true;

    @PrePersist
    protected void onCreate() {
        createdDate = LocalDateTime.now();
        if (approvedStatus == null) {
            approvedStatus = ApprovalStatus.PROGRESS;
        }
        if (status == null) {
            status = true;
        }
    }

    public enum ApprovalStatus {
        PROGRESS,
        APPROVED
    }
}