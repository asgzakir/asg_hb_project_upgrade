package com.asg.hb.accounts.repository;

import com.asg.hb.accounts.model.AccountStakeholderLedgerMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccountStakeholderLedgerMappingRepository extends JpaRepository<AccountStakeholderLedgerMapping, Long> {

    List<AccountStakeholderLedgerMapping> findByStakeholderId(Long stakeholderId);

    List<AccountStakeholderLedgerMapping> findByStakeholderIdAndIsActive(Long stakeholderId, Boolean isActive);

    void deleteByStakeholderId(Long stakeholderId);

    @Query("SELECT aslm FROM AccountStakeholderLedgerMapping aslm " +
            "WHERE aslm.stakeholder.id = :stakeholderId AND aslm.partyType = :partyType")
    List<AccountStakeholderLedgerMapping> findByStakeholderIdAndPartyType(
            @Param("stakeholderId") Long stakeholderId,
            @Param("partyType") String partyType);

    @Query("SELECT aslm FROM AccountStakeholderLedgerMapping aslm " +
            "WHERE aslm.chartOfAccounts.id = :chartOfAccountsId")
    List<AccountStakeholderLedgerMapping> findByChartOfAccountsId(@Param("chartOfAccountsId") Long chartOfAccountsId);
}