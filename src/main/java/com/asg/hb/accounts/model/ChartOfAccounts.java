package com.asg.hb.accounts.model;

import com.asg.hb.common.util.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "chart_of_accounts", indexes = {
        @Index(name = "idx_account_code", columnList = "account_code"),
        @Index(name = "idx_parent_code", columnList = "parent_code"),
        @Index(name = "idx_control_account", columnList = "is_control_account, control_account_type"),
        @Index(name = "idx_ledger_type", columnList = "ledger_type"),
        @Index(name = "idx_account_type", columnList = "account_type"),
        @Index(name = "idx_level", columnList = "level")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChartOfAccounts extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Account code is required")
    @Size(max = 50, message = "Account code cannot exceed 50 characters")
    @Column(name = "account_code", unique = true, nullable = false)
    private String accountCode;

    @NotBlank(message = "Account name is required")
    @Size(max = 255, message = "Account name cannot exceed 255 characters")
    @Column(name = "account_name", nullable = false)
    private String accountName;

    @NotBlank(message = "Account type is required")
    @Size(max = 50, message = "Account type cannot exceed 50 characters")
    @Column(name = "account_type", nullable = false)
    private String accountType;

    @Size(max = 50, message = "Parent code cannot exceed 50 characters")
    @Column(name = "parent_code")
    private String parentCode;

    @Min(value = 0, message = "Level must be non-negative")
    @Column(name = "level", nullable = false)
    private Integer level;

    @Column(name = "is_header")
    @Builder.Default
    private Boolean isHeader = false;

    @Column(name = "is_control_account")
    @Builder.Default
    private Boolean isControlAccount = false;

    @Size(max = 50, message = "Control account type cannot exceed 50 characters")
    @Column(name = "control_account_type", length = 50)
    private String controlAccountType;

    @NotBlank(message = "Normal balance is required")
    @Size(max = 10, message = "Normal balance cannot exceed 10 characters")
    @Column(name = "normal_balance", nullable = false, length = 10)
    private String normalBalance;

    @DecimalMin(value = "0.0", inclusive = true, message = "Opening balance must be non-negative")
    @Column(name = "opening_balance", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal openingBalance = BigDecimal.ZERO;

    @Column(name = "current_balance", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal currentBalance = BigDecimal.ZERO;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Min(value = 0, message = "Display order must be non-negative")
    @Column(name = "display_order")
    private Integer displayOrder;

    @NotBlank(message = "Ledger type is required")
    @Size(max = 20, message = "Ledger type cannot exceed 20 characters")
    @Column(name = "ledger_type", length = 20, nullable = false)
    @Builder.Default
    private String ledgerType = "General Ledger";

    @Column(name = "is_system")
    @Builder.Default
    private Boolean isSystem = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_code", referencedColumnName = "account_code",
            insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "fk_parent"))
    private ChartOfAccounts parent;

    @OneToMany(mappedBy = "parent", fetch = FetchType.LAZY)
    @Builder.Default
    private List<ChartOfAccounts> children = new ArrayList<>();

    @OneToMany(mappedBy = "chartOfAccounts", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AccountPolicyChartOfAccounts> accountPolicyChartOfAccounts = new HashSet<>();

    @PrePersist
    protected void onCreate() {
        if (isHeader == null) {
            isHeader = false;
        }
        if (isControlAccount == null) {
            isControlAccount = false;
        }
        if (isActive == null) {
            isActive = true;
        }
        if (isSystem == null) {
            isSystem = false;
        }
        if (openingBalance == null) {
            openingBalance = BigDecimal.ZERO;
        }
        if (currentBalance == null) {
            currentBalance = BigDecimal.ZERO;
        }
        if (ledgerType == null || ledgerType.trim().isEmpty()) {
            ledgerType = "General Ledger";
        }
    }
}