package com.asg.hb.accounts.model;

import com.asg.hb.common.enums.PartyType;
import com.asg.hb.common.util.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(
        name = "account_opening_balances",
        indexes = {
                @Index(name = "idx_fiscal_year", columnList = "fiscal_year"),
                @Index(name = "idx_account", columnList = "account_id"),
                @Index(name = "idx_stakeholder", columnList = "stakeholder_id"),
                @Index(name = "idx_party_type", columnList = "party_type")
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_opening_balance",
                        columnNames = {
                                "fiscal_year",
                                "account_id",
                                "stakeholder_id",
                                "cost_center_id"
                        }
                )
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountOpeningBalance extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Fiscal year is required")
    @Min(value = 2000, message = "Fiscal year must be >= 2000")
    @Max(value = 2100, message = "Fiscal year must be <= 2100")
    @Column(name = "fiscal_year", nullable = false)
    private Integer fiscalYear;

    @NotNull(message = "Chart of Account is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private ChartOfAccounts chartOfAccounts;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stakeholder_id")
    private AccountStakeholders stakeholders;

    @NotNull(message = "Party type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "party_type", length = 30)
    private PartyType partyType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cost_center_id")
    private AccountCostCenter costCenter;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = true, message = "Opening debit cannot be negative")
    @Column(name = "opening_debit", precision = 18, scale = 2)
    private BigDecimal openingDebit = BigDecimal.ZERO;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = true, message = "Opening credit cannot be negative")
    @Digits(integer = 16, fraction = 2)
    @Column(name = "opening_credit", precision = 18, scale = 2)
    private BigDecimal openingCredit = BigDecimal.ZERO;

    @Column(name = "net_balance", precision = 18, scale = 2, insertable = false, updatable = false)
    private BigDecimal netBalance;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    @Column(name = "notes", length = 500)
    private String notes;

    @PrePersist
    @PreUpdate
    private void validateAndCalculate() {

        if (openingDebit.signum() > 0 && openingCredit.signum() > 0) {
            throw new IllegalStateException("Opening debit and credit cannot both be greater than zero");
        }

        this.netBalance = openingDebit.subtract(openingCredit);
    }
}
