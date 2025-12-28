package com.asg.hb.sales.repository;

import com.asg.hb.sales.model.SetupCustomerTypes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SetupCustomerTypesRepository extends JpaRepository<SetupCustomerTypes, Long> {
    Optional<SetupCustomerTypes> findByCode(String code);
    Optional<SetupCustomerTypes> findByName(String name);
}
