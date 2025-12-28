package com.asg.hb.hrm.repository;

import com.asg.hb.hrm.model.HrmEmployees;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HrmEmployeesRepository extends JpaRepository<HrmEmployees, Long> {
    Optional<HrmEmployees> findByCode(String code);

    @Query("SELECT e.code FROM HrmEmployees e WHERE e.code IS NOT NULL")
    List<String> findAllCodes();
}