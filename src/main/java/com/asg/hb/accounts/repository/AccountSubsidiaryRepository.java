package com.asg.hb.accounts.repository;

import com.asg.hb.accounts.model.AccountSubsidiary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountSubsidiaryRepository extends JpaRepository<AccountSubsidiary, Long> {
    Optional<AccountSubsidiary> findByCode(String code);

    @Query("SELECT e.code FROM AccountSubsidiary e WHERE e.code IS NOT NULL")
    List<String> findAllCodes();
}