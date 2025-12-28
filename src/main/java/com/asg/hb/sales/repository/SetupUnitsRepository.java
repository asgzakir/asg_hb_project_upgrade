package com.asg.hb.sales.repository;

import com.asg.hb.sales.model.SetupUnits;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SetupUnitsRepository extends JpaRepository<SetupUnits, Long> {
    Optional<SetupUnits> findByCode(String code);

    @Query("SELECT e.code FROM SetupUnits e WHERE e.code IS NOT NULL")
    List<String> findAllCodes();
}