package com.asg.hb.accounts_previous.repository;

import com.asg.hb.accounts_previous.model.AccountLedgers;
import com.asg.hb.common.util.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountLedgersRepository extends JpaRepository<AccountLedgers, Long> {
    Optional<AccountLedgers> findByCode(String code);
    Optional<AccountLedgers> findByName(String name);
    List<AccountLedgers> findByLedgerTypeId(Long ledgerTypeId);
    List<AccountLedgers> findByGroupId(Long groupId);
    List<AccountLedgers> findBySubGroupId(Long subGroupId);
    List<AccountLedgers> findByApprovedStatus(ApprovalStatus approvedStatus);
}