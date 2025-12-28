package com.asg.hb.sales.repository;

import com.asg.hb.sales.model.SetupUpazilas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SetupUpazilasRepository extends JpaRepository<SetupUpazilas, Long> {
    Optional<SetupUpazilas> findByCode(String code);
    Optional<SetupUpazilas> findByName(String name);
    List<SetupUpazilas> findByDivisionId(Long divisionId);
    List<SetupUpazilas> findByDistrictId(Long districtId);
}