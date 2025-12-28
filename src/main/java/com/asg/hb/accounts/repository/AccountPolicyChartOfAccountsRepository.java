package com.asg.hb.accounts.repository;

import com.asg.hb.accounts.model.AccountPolicyChartOfAccounts;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountPolicyChartOfAccountsRepository extends JpaRepository<AccountPolicyChartOfAccounts, AccountPolicyChartOfAccounts.AccountPolicyChartOfAccountsId> {

    List<AccountPolicyChartOfAccounts> findDistinctByVoucherType(String voucherType);

    boolean existsByVoucherType(String voucherType);

    List<AccountPolicyChartOfAccounts> findDistinctByVoucherTypeIn(List<String> voucherTypes);

    @Query("SELECT DISTINCT apc.chartOfAccounts.id FROM AccountPolicyChartOfAccounts apc " +
            "WHERE apc.voucherType = :voucherType")
    List<Long> findChartOfAccountsIdsByVoucherType(@Param("voucherType") String voucherType);

    @Query("SELECT DISTINCT apc.chartOfAccounts.id FROM AccountPolicyChartOfAccounts apc " +
            "JOIN apc.chartOfAccounts coa " +
            "WHERE apc.voucherType = :voucherType " +
            "ORDER BY coa.accountCode")
    List<Long> findChartOfAccountsIdsByVoucherTypeOrdered(@Param("voucherType") String voucherType);

    @Query("SELECT DISTINCT apc.chartOfAccounts.id FROM AccountPolicyChartOfAccounts apc " +
            "WHERE apc.voucherType IN :voucherTypes")
    List<Long> findChartOfAccountsIdsByVoucherTypeIn(@Param("voucherTypes") List<String> voucherTypes);

    @Query("SELECT DISTINCT apc.chartOfAccounts.id FROM AccountPolicyChartOfAccounts apc " +
            "WHERE apc.voucherType = :voucherType AND apc.accountPolicy.id = :accountPolicyId")
    List<Long> findChartOfAccountsIdsByVoucherTypeAndAccountPolicy(
            @Param("voucherType") String voucherType,
            @Param("accountPolicyId") Long accountPolicyId);

    @Query("SELECT new map(coa.id as id, coa.accountCode as accountCode, coa.accountName as accountName) " +
            "FROM AccountPolicyChartOfAccounts apc " +
            "JOIN apc.chartOfAccounts coa " +
            "WHERE apc.voucherType IN :voucherTypes " +
            "ORDER BY coa.accountCode")
    List<java.util.Map<String, Object>> findChartOfAccountsDetailsByVoucherTypeIn(@Param("voucherTypes") List<String> voucherTypes);

    @Query("SELECT COUNT(DISTINCT apc.chartOfAccounts.id) FROM AccountPolicyChartOfAccounts apc " +
            "WHERE apc.voucherType = :voucherType")
    long countDistinctChartOfAccountsByVoucherType(@Param("voucherType") String voucherType);

    @Query(value = "SELECT DISTINCT apc.chartOfAccounts.id FROM AccountPolicyChartOfAccounts apc " +
            "WHERE apc.voucherType = :voucherType",
            countQuery = "SELECT COUNT(DISTINCT apc.chartOfAccounts.id) FROM AccountPolicyChartOfAccounts apc " +
                    "WHERE apc.voucherType = :voucherType")
    org.springframework.data.domain.Page<Long> findChartOfAccountsIdsByVoucherTypePaged(
            @Param("voucherType") String voucherType,
            org.springframework.data.domain.Pageable pageable);

    @Query("SELECT apc.voucherType, COUNT(DISTINCT apc.chartOfAccounts.id) " +
            "FROM AccountPolicyChartOfAccounts apc " +
            "WHERE apc.voucherType IN :voucherTypes " +
            "GROUP BY apc.voucherType")
    List<Object[]> countChartOfAccountsByVoucherTypes(@Param("voucherTypes") List<String> voucherTypes);

}