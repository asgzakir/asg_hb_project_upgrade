package com.asg.hb.sales.repository;

import com.asg.hb.sales.model.SetupDistricts;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SetupDistrictsRepository extends JpaRepository<SetupDistricts, Long> {
    Optional<SetupDistricts> findByCode(String code);
    Optional<SetupDistricts> findByName(String name);
    List<SetupDistricts> findByDivisionId(Long divisionId);
}