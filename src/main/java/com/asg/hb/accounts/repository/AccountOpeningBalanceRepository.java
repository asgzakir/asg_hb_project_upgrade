package com.asg.hb.accounts.repository;

import com.asg.hb.accounts.model.AccountOpeningBalance;
import com.asg.hb.common.enums.PartyType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountOpeningBalanceRepository extends JpaRepository<AccountOpeningBalance, Long> {

    /**
     * Find opening balance by fiscal year and account
     */
    @Query("SELECT aob FROM AccountOpeningBalance aob " +
            "WHERE aob.fiscalYear = :fiscalYear " +
            "AND aob.chartOfAccounts.id = :accountId")
    List<AccountOpeningBalance> findByFiscalYearAndAccount(
            @Param("fiscalYear") Integer fiscalYear,
            @Param("accountId") Long accountId
    );

    /**
     * Find opening balance by fiscal year
     */
    @Query("SELECT aob FROM AccountOpeningBalance aob " +
            "WHERE aob.fiscalYear = :fiscalYear " +
            "ORDER BY aob.chartOfAccounts.accountCode")
    List<AccountOpeningBalance> findByFiscalYear(@Param("fiscalYear") Integer fiscalYear);

    /**
     * Find opening balance by fiscal year and party type
     */
    @Query("SELECT aob FROM AccountOpeningBalance aob " +
            "WHERE aob.fiscalYear = :fiscalYear " +
            "AND aob.partyType = :partyType " +
            "ORDER BY aob.chartOfAccounts.accountCode")
    List<AccountOpeningBalance> findByFiscalYearAndPartyType(
            @Param("fiscalYear") Integer fiscalYear,
            @Param("partyType") PartyType partyType
    );

    /**
     * Check if opening balance exists for given combination
     */
    @Query("SELECT COUNT(aob) > 0 FROM AccountOpeningBalance aob " +
            "WHERE aob.fiscalYear = :fiscalYear " +
            "AND aob.chartOfAccounts.id = :accountId " +
            "AND (:stakeholderId IS NULL OR aob.stakeholders.id = :stakeholderId) " +
            "AND (:costCenterId IS NULL OR aob.costCenter.id = :costCenterId) " +
            "AND (:id IS NULL OR aob.id != :id)")
    boolean existsByUniqueConstraint(
            @Param("fiscalYear") Integer fiscalYear,
            @Param("accountId") Long accountId,
            @Param("stakeholderId") Long stakeholderId,
            @Param("costCenterId") Long costCenterId,
            @Param("id") Long id
    );

    /**
     * Get distinct fiscal years
     */
    @Query("SELECT DISTINCT aob.fiscalYear FROM AccountOpeningBalance aob ORDER BY aob.fiscalYear DESC")
    List<Integer> findDistinctFiscalYears();
}