package com.asg.hb.sales.repository;

import com.asg.hb.sales.model.SetupCustomerSubTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SetupCustomerSubTypesRepository extends JpaRepository<SetupCustomerSubTypes, Long> {
    Optional<SetupCustomerSubTypes> findByCode(String code);
    Optional<SetupCustomerSubTypes> findByName(String name);
}