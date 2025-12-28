package com.asg.hb.sales.repository;

import com.asg.hb.sales.model.SetupDivisions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SetupDivisionsRepository extends JpaRepository<SetupDivisions, Long> {
    Optional<SetupDivisions> findByCode(String code);
    Optional<SetupDivisions> findByName(String name);
}