package com.asg.hb.accounts.repository;

import com.asg.hb.accounts.model.AccountPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountPolicyRepository extends JpaRepository<AccountPolicy, Long> {
    Optional<AccountPolicy> findByCode(String code);

    @Query("SELECT e.code FROM AccountPolicy e WHERE e.code IS NOT NULL")
    List<String> findAllCodes();

    List<AccountPolicy> findByVoucherType(String voucherType);

    boolean existsByVoucherType(String voucherType);
}