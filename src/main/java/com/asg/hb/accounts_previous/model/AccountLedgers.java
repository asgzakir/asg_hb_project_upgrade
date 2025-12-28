package com.asg.hb.accounts_previous.model;

import com.asg.hb.common.util.ApprovalStatus;
import com.asg.hb.common.util.AuditableEntity;
import com.asg.hb.admin.model.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "account_ledgers")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class AccountLedgers extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ledger_type_id", nullable = false)
    private AccountLedgerTypes ledgerType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private AccountGroups group;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_group_id", nullable = false)
    private AccountSubGroups subGroup;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "name_bangla", length = 100)
    private String nameBangla;

    @Enumerated(EnumType.STRING)
    @Column(name = "approved_status", length = 20)
    private ApprovalStatus approvedStatus = ApprovalStatus.PROGRESS;

    @Column(name = "approved_date")
    private LocalDateTime approvedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column(nullable = false)
    private Boolean status = true;
}