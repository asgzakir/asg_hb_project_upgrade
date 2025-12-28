package com.asg.hb.sales.repository;

import com.asg.hb.sales.model.SetupThanas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SetupThanasRepository extends JpaRepository<SetupThanas, Long> {
    Optional<SetupThanas> findByCode(String code);
    Optional<SetupThanas> findByName(String name);
    List<SetupThanas> findByDivisionId(Long divisionId);
    List<SetupThanas> findByDistrictId(Long districtId);
    List<SetupThanas> findByUpazilaId(Long upazilaId);
}