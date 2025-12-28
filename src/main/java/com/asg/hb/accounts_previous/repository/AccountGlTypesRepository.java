package com.asg.hb.accounts_previous.repository;

import com.asg.hb.accounts_previous.model.AccountGlTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountGlTypesRepository extends JpaRepository<AccountGlTypes, Long> {
    Optional<AccountGlTypes> findByCode(String code);
    Optional<AccountGlTypes> findByName(String name);
}