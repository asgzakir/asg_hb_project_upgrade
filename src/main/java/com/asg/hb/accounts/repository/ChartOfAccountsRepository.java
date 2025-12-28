package com.asg.hb.accounts.repository;

import com.asg.hb.accounts.model.ChartOfAccounts;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChartOfAccountsRepository extends JpaRepository<ChartOfAccounts, Long> {

    Optional<ChartOfAccounts> findByAccountCode(String accountCode);

    Optional<ChartOfAccounts> findByAccountName(String accountName);

    List<ChartOfAccounts> findByParentCodeOrderByDisplayOrderAsc(String parentCode);

    List<ChartOfAccounts> findByParentCodeIsNullOrderByDisplayOrderAsc();

    List<ChartOfAccounts> findByAccountTypeOrderByAccountCodeAsc(String accountType);

    List<ChartOfAccounts> findByIsHeaderOrderByAccountCodeAsc(Boolean isHeader);

    List<ChartOfAccounts> findByIsControlAccountOrderByAccountCodeAsc(Boolean isControlAccount);

    @Query("SELECT c FROM ChartOfAccounts c WHERE c.level = :level ORDER BY c.accountCode ASC")
    List<ChartOfAccounts> findByLevel(@Param("level") Integer level);

    @Query("SELECT c FROM ChartOfAccounts c WHERE c.parentCode = :parentCode ORDER BY c.displayOrder ASC, c.accountCode ASC")
    List<ChartOfAccounts> findActiveChildrenByParentCode(@Param("parentCode") String parentCode);

    @Query("SELECT COUNT(c) > 0 FROM ChartOfAccounts c WHERE c.parentCode = :accountCode")
    boolean hasChildren(@Param("accountCode") String accountCode);

    @Query("SELECT c FROM ChartOfAccounts c WHERE c.isActive = true AND c.isHeader = false ORDER BY c.accountCode ASC")
    List<ChartOfAccounts> findAllLeafAccounts();

    // Methods for level-based queries

    List<ChartOfAccounts> findByLevelAndParentCodeIsNull(Integer level);

    List<ChartOfAccounts> findByParentCodeAndLevel(String parentCode, Integer level);

    List<ChartOfAccounts> findByLevelOrderByAccountCodeAsc(Integer level);
}