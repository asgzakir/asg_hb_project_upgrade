package com.asg.hb.accounts_previous.repository;

import com.asg.hb.accounts_previous.model.AccountSubGroups;
import com.asg.hb.common.util.ApprovalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountSubGroupsRepository extends JpaRepository<AccountSubGroups, Long> {
    Optional<AccountSubGroups> findByCode(String code);
    Optional<AccountSubGroups> findByName(String name);
    List<AccountSubGroups> findByLedgerTypeId(Long ledgerTypeId);
    List<AccountSubGroups> findByGroupId(Long groupId);
    List<AccountSubGroups> findByApprovedStatus(ApprovalStatus approvedStatus);
}