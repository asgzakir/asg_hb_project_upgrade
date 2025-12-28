package com.asg.hb.accounts.model;

import com.asg.hb.common.util.AuditableEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "account_policy_chart_of_accounts")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class AccountPolicyChartOfAccounts extends AuditableEntity {

    @EmbeddedId
    private AccountPolicyChartOfAccountsId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("accountPolicyId")
    @JoinColumn(name = "account_policy_id")
    private AccountPolicy accountPolicy;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("chartOfAccountsId")
    @JoinColumn(name = "chart_of_accounts_id")
    private ChartOfAccounts chartOfAccounts;

    @Column(name = "voucher_type", nullable = false, length = 255)
    private String voucherType;

    // Composite key class
    @Embeddable
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AccountPolicyChartOfAccountsId implements Serializable {
        @Column(name = "account_policy_id")
        private Long accountPolicyId;

        @Column(name = "chart_of_accounts_id")
        private Long chartOfAccountsId;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            AccountPolicyChartOfAccountsId that = (AccountPolicyChartOfAccountsId) o;
            return Objects.equals(accountPolicyId, that.accountPolicyId) &&
                    Objects.equals(chartOfAccountsId, that.chartOfAccountsId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(accountPolicyId, chartOfAccountsId);
        }
    }

    // Override equals and hashCode to use business key (chartOfAccounts)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AccountPolicyChartOfAccounts that = (AccountPolicyChartOfAccounts) o;
        return Objects.equals(chartOfAccounts, that.chartOfAccounts) &&
                Objects.equals(accountPolicy, that.accountPolicy);
    }

    @Override
    public int hashCode() {
        return Objects.hash(chartOfAccounts != null ? chartOfAccounts.getId() : null,
                accountPolicy != null ? accountPolicy.getId() : null);
    }
}