package com.asg.hb.accounts_previous.model;

import com.asg.hb.common.util.ApprovalStatus;
import com.asg.hb.common.util.AuditableEntity;
import com.asg.hb.admin.model.User;
import com.asg.hb.accounts.model.AccountStakeholders;
import com.asg.hb.sales.model.SetupAreas;
import com.asg.hb.sales.model.SetupDivisions;
import com.asg.hb.sales.model.SetupMarkets;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "account_sub_ledgers")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class AccountSubLedgers extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ledger_type_id", nullable = false)
    private AccountLedgerTypes ledgerType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gl_type_id")
    private AccountGlTypes glType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private AccountGroups group;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sub_group_id", nullable = false)
    private AccountSubGroups subGroup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ledger_id", nullable = false)
    private AccountLedgers ledger;

    @Column(nullable = false)
    private String name;

    @Column(name = "name_bangla")
    private String nameBangla;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private AccountStakeholders customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "division_id")
    private SetupDivisions division;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "area_id")
    private SetupAreas area;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "market_id")
    private SetupMarkets market;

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

    @Column(name = "type", length = 100)
    private String type;

    @Column(name = "cat_code", length = 100)
    private String catCode;

    @Column(name = "sub_cat_code", length = 100)
    private String subCatCode;

    @Column(name = "total_trn_qty", length = 100)
    private String totalTrnQty;
}