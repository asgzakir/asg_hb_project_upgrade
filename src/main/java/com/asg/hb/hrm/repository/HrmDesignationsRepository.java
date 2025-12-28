package com.asg.hb.hrm.repository;

import com.asg.hb.hrm.model.HrmDesignations;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HrmDesignationsRepository extends JpaRepository<HrmDesignations, Long> {
    Optional<HrmDesignations> findByCode(String code);

    @Query("SELECT e.code FROM HrmDesignations e WHERE e.code IS NOT NULL")
    List<String> findAllCodes();
}