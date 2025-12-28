package com.asg.hb.accounts_previous.repository;

import com.asg.hb.accounts_previous.model.AccountGroups;
import com.asg.hb.common.util.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountGroupsRepository extends JpaRepository<AccountGroups, Long> {
    Optional<AccountGroups> findByCode(String code);
    Optional<AccountGroups> findByName(String name);
    List<AccountGroups> findByLedgerTypeId(Long ledgerTypeId);
    List<AccountGroups> findByApprovedStatus(ApprovalStatus approvedStatus);
}