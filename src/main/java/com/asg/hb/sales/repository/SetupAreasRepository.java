package com.asg.hb.sales.repository;

import com.asg.hb.sales.model.SetupAreas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SetupAreasRepository extends JpaRepository<SetupAreas, Long> {
    Optional<SetupAreas> findByCode(String code);
    Optional<SetupAreas> findByName(String name);
    List<SetupAreas> findByDivisionId(Long divisionId);
}