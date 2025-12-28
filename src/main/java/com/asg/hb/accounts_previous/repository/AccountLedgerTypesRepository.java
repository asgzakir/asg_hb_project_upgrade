package com.asg.hb.accounts_previous.repository;

import com.asg.hb.accounts_previous.model.AccountLedgerTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountLedgerTypesRepository extends JpaRepository<AccountLedgerTypes, Long> {
    Optional<AccountLedgerTypes> findByCode(String code);
    Optional<AccountLedgerTypes> findByName(String name);
}