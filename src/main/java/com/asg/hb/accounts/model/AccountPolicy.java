package com.asg.hb.accounts.model;

import com.asg.hb.common.util.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "account_policy", indexes = {
        @Index(name = "idx_account_policy_code", columnList = "code"),
        @Index(name = "idx_account_policy_voucher_type", columnList = "voucher_type")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class AccountPolicy extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Account policy code is required")
    @Size(max = 50, message = "Code cannot exceed 50 characters")
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @NotBlank(message = "Voucher type is required")
    @Size(max = 255, message = "Voucher type cannot exceed 255 characters")
    @Column(name = "voucher_type", nullable = false, length = 255)
    private String voucherType;

    @OneToMany(mappedBy = "accountPolicy", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AccountPolicyChartOfAccounts> accountPolicyChartOfAccounts = new ArrayList<>();

    @Size(max = 255, message = "Remarks cannot exceed 255 characters")
    @Column(name = "remarks", length = 255)
    private String remarks;

    // Helper methods to manage the relationship with voucher_type
    public void addChartOfAccounts(ChartOfAccounts chartOfAccounts, String voucherType) {
        AccountPolicyChartOfAccounts apCoa = new AccountPolicyChartOfAccounts();
        AccountPolicyChartOfAccounts.AccountPolicyChartOfAccountsId id =
                new AccountPolicyChartOfAccounts.AccountPolicyChartOfAccountsId();
        id.setAccountPolicyId(this.id);
        id.setChartOfAccountsId(chartOfAccounts.getId());

        apCoa.setId(id);
        apCoa.setAccountPolicy(this);
        apCoa.setChartOfAccounts(chartOfAccounts);
        apCoa.setVoucherType(voucherType);

        accountPolicyChartOfAccounts.add(apCoa);
    }

    public void removeChartOfAccounts(ChartOfAccounts chartOfAccounts) {
        accountPolicyChartOfAccounts.removeIf(apCoa ->
                apCoa.getChartOfAccounts().getId().equals(chartOfAccounts.getId()));
    }

    public void clearChartOfAccounts() {
        accountPolicyChartOfAccounts.clear();
    }

    // Convenience method to get Chart of Accounts directly
    public Set<ChartOfAccounts> getChartOfAccounts() {
        Set<ChartOfAccounts> charts = new HashSet<>();
        for (AccountPolicyChartOfAccounts apCoa : accountPolicyChartOfAccounts) {
            charts.add(apCoa.getChartOfAccounts());
        }
        return charts;
    }
}