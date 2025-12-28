package com.asg.hb.accounts.repository;

import com.asg.hb.accounts.model.AccountPeriod;
import com.asg.hb.common.enums.PeriodNumber;
import com.asg.hb.common.enums.PeriodStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountPeriodRepository extends JpaRepository<AccountPeriod, Long> {

    /**
     * Find period by fiscal year and period number
     */
    @Query("SELECT ap FROM AccountPeriod ap " +
            "WHERE ap.fiscalYear = :fiscalYear " +
            "AND ap.periodNumber = :periodNumber")
    Optional<AccountPeriod> findByFiscalYearAndPeriodNumber(
            @Param("fiscalYear") Integer fiscalYear,
            @Param("periodNumber") PeriodNumber periodNumber
    );

    /**
     * Find all periods for a fiscal year
     */
    @Query("SELECT ap FROM AccountPeriod ap " +
            "WHERE ap.fiscalYear = :fiscalYear " +
            "ORDER BY ap.periodNumber")
    List<AccountPeriod> findByFiscalYear(@Param("fiscalYear") Integer fiscalYear);

    /**
     * Find periods by status
     */
    @Query("SELECT ap FROM AccountPeriod ap " +
            "WHERE ap.status = :status " +
            "ORDER BY ap.fiscalYear DESC, ap.periodNumber")
    List<AccountPeriod> findByStatus(@Param("status") PeriodStatus status);

    /**
     * Find periods by fiscal year and status
     */
    @Query("SELECT ap FROM AccountPeriod ap " +
            "WHERE ap.fiscalYear = :fiscalYear " +
            "AND ap.status = :status " +
            "ORDER BY ap.periodNumber")
    List<AccountPeriod> findByFiscalYearAndStatus(
            @Param("fiscalYear") Integer fiscalYear,
            @Param("status") PeriodStatus status
    );

    /**
     * Check if period exists for given fiscal year and period number
     */
    @Query("SELECT COUNT(ap) > 0 FROM AccountPeriod ap " +
            "WHERE ap.fiscalYear = :fiscalYear " +
            "AND ap.periodNumber = :periodNumber " +
            "AND (:id IS NULL OR ap.id != :id)")
    boolean existsByFiscalYearAndPeriodNumber(
            @Param("fiscalYear") Integer fiscalYear,
            @Param("periodNumber") PeriodNumber periodNumber,
            @Param("id") Long id
    );

    /**
     * Get distinct fiscal years
     */
    @Query("SELECT DISTINCT ap.fiscalYear FROM AccountPeriod ap ORDER BY ap.fiscalYear DESC")
    List<Integer> findDistinctFiscalYears();

    /**
     * Find all open periods
     */
    @Query("SELECT ap FROM AccountPeriod ap " +
            "WHERE ap.status = 'OPEN' " +
            "ORDER BY ap.fiscalYear DESC, ap.periodNumber")
    List<AccountPeriod> findAllOpenPeriods();

    /**
     * Count periods by fiscal year
     */
    @Query("SELECT COUNT(ap) FROM AccountPeriod ap WHERE ap.fiscalYear = :fiscalYear")
    long countByFiscalYear(@Param("fiscalYear") Integer fiscalYear);
}