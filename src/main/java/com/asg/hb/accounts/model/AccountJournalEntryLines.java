package com.asg.hb.accounts.model;

import com.asg.hb.common.util.AuditableEntity;
import com.asg.hb.sales.model.SetupAreas;
import com.asg.hb.sales.model.SetupDivisions;
import com.asg.hb.sales.model.SetupMarkets;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "account_journal_entry_lines", indexes = {
        @Index(name = "idx_entry_id", columnList = "journal_entry_id"),
        @Index(name = "idx_account_code", columnList = "account_ledger_id"),
        @Index(name = "idx_stack_holder", columnList = "stack_holder_id"),
        @Index(name = "idx_line_number", columnList = "line_number")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountJournalEntryLines extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Journal entry is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_entry"))
    private AccountJournalEntry journalEntry;

    @NotNull(message = "Line number is required")
    @Column(name = "line_number", nullable = false)
    private Integer lineNumber;

    @NotNull(message = "Entry date is required")
    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    // Account Information
    // ChartOfAccounts (level=1)
    @NotNull(message = "Account ledger type is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_ledger_type_id", nullable = false)
    private ChartOfAccounts chartOfAccountsAccountLedgerType;

    // ChartOfAccounts (level=2)
    @NotNull(message = "Account group is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_group_id", nullable = false)
    private ChartOfAccounts chartOfAccountsAccountGroup;

    // ChartOfAccounts (level=3)
    @NotNull(message = "Account subgroup is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_subgroup_id", nullable = false)
    private ChartOfAccounts chartOfAccountsAccountSubgroup;

    // ChartOfAccounts (level=4)
    @NotNull(message = "Account ledger is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_ledger_id", nullable = false)
    private ChartOfAccounts chartOfAccountsAccountLedger;

    // ChartOfAccounts (level=5)
    @NotNull(message = "Account subledger is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_subledger_id", nullable = false)
    private ChartOfAccounts chartOfAccountsAccountSubledger;

    // Party Information (for subsidiary ledger)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stack_holder_id")
    private AccountStakeholders accountStakeholders;

    @Size(max = 50, message = "Party type cannot exceed 50 characters")
    @Column(name = "party_type", length = 50, nullable = true)
    private String partyType; // Customer, Vendor, Non Customer

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "division_id")
    private SetupDivisions setupDivisions;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "area_id")
    private SetupAreas setupAreas;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "market_id")
    private SetupMarkets setupMarkets;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subsidiary_id")
    private AccountSubsidiary accountSubsidiary;

    // Transaction Details
    @Size(max = 5000, message = "Description cannot exceed 5000 characters")
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "Debit amount is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Debit amount must be zero or positive")
    @Column(name = "debit_amount", precision = 15, scale = 2)
    private BigDecimal debitAmount = BigDecimal.ZERO;

    @NotNull(message = "Credit amount is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Credit amount must be zero or positive")
    @Column(name = "credit_amount", precision = 15, scale = 2)
    private BigDecimal creditAmount = BigDecimal.ZERO;

    // Additional Information
    @Size(max = 50, message = "Cost center cannot exceed 50 characters")
    @Column(name = "cost_center", length = 50)
    private String costCenter;

    @PrePersist
    protected void onCreate() {
        if (debitAmount == null) {
            debitAmount = BigDecimal.ZERO;
        }
        if (creditAmount == null) {
            creditAmount = BigDecimal.ZERO;
        }
    }
}