package com.asg.hb.sales.repository;

import com.asg.hb.sales.model.SetupMarkets;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SetupMarketsRepository extends JpaRepository<SetupMarkets, Long> {
    Optional<SetupMarkets> findByCode(String code);
    Optional<SetupMarkets> findByName(String name);
    List<SetupMarkets> findByDivisionId(Long divisionId);
    List<SetupMarkets> findByAreaId(Long areaId);
}