package com.asg.hb.accounts.repository;

import com.asg.hb.accounts.model.AccountCostCenter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountCostCenterRepository extends JpaRepository<AccountCostCenter, Long> {
    Optional<AccountCostCenter> findByCode(String code);

    @Query("SELECT e.code FROM AccountCostCenter e WHERE e.code IS NOT NULL")
    List<String> findAllCodes();
}