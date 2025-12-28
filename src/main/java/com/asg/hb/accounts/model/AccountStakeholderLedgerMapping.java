package com.asg.hb.accounts.model;

import com.asg.hb.common.util.AuditableEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "account_stakeholder_ledger_mapping")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class AccountStakeholderLedgerMapping extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stakeholder_id", nullable = false)
    private AccountStakeholders stakeholder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chart_of_accounts_id", nullable = false)
    private ChartOfAccounts chartOfAccounts;

    @Column(name = "party_type", nullable = false, length = 20)
    private String partyType;

    @Column(name = "mapping_type", length = 50)
    private String mappingType;

    @Column(name = "transaction_type", length = 50)
    private String transactionType;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}