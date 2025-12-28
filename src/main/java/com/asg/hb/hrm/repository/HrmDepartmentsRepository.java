package com.asg.hb.hrm.repository;

import com.asg.hb.hrm.model.HrmDepartments;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HrmDepartmentsRepository extends JpaRepository<HrmDepartments, Long> {
    Optional<HrmDepartments> findByCode(String code);

    @Query("SELECT e.code FROM HrmDepartments e WHERE e.code IS NOT NULL")
    List<String> findAllCodes();
}