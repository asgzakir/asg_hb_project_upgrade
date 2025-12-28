package com.asg.hb.accounts_previous.repository;

import com.asg.hb.accounts_previous.model.AccountSubLedgers;
import com.asg.hb.common.util.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountSubLedgersRepository extends JpaRepository<AccountSubLedgers, Long> {
    Optional<AccountSubLedgers> findByCode(String code);
    Optional<AccountSubLedgers> findByName(String name);
    List<AccountSubLedgers> findByLedgerTypeId(Long ledgerTypeId);
    List<AccountSubLedgers> findByGlTypeId(Long glTypeId);
    List<AccountSubLedgers> findByGroupId(Long groupId);
    List<AccountSubLedgers> findBySubGroupId(Long subGroupId);
    List<AccountSubLedgers> findByLedgerId(Long ledgerId);
    List<AccountSubLedgers> findByCustomerId(Long customerId);
    List<AccountSubLedgers> findByDivisionId(Long divisionId);
    List<AccountSubLedgers> findByAreaId(Long areaId);
    List<AccountSubLedgers> findByMarketId(Long marketId);
    List<AccountSubLedgers> findByApprovedStatus(ApprovalStatus approvedStatus);
}