package com.asg.hb.accounts.repository;

import com.asg.hb.accounts.model.AccountJournalEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountJournalEntryRepository extends JpaRepository<AccountJournalEntry, Integer> {

    Optional<AccountJournalEntry> findByCode(String code);

    List<AccountJournalEntry> findByEntryType(String entryType);

    List<AccountJournalEntry> findByStatus(String status);

    Page<AccountJournalEntry> findByEntryType(String entryType, Pageable pageable);

    Page<AccountJournalEntry> findByStatus(String status, Pageable pageable);

    Page<AccountJournalEntry> findByEntryTypeAndStatus(String entryType, String status, Pageable pageable);

    List<AccountJournalEntry> findByEntryDateBetween(LocalDate startDate, LocalDate endDate);

    Page<AccountJournalEntry> findByEntryDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);

    List<AccountJournalEntry> findByAccountStakeholdersId(Integer stakeholderId);

    Page<AccountJournalEntry> findByAccountStakeholdersId(Integer stakeholderId, Pageable pageable);

    @Query("SELECT COALESCE(MAX(CAST(SUBSTRING(j.code, :prefixLength + 1, LENGTH(j.code)) AS integer)), 0) " +
            "FROM AccountJournalEntry j " +
            "WHERE j.entryType = :entryType AND j.code LIKE :prefix%")
    Integer findMaxCodeNumberByEntryType(@Param("entryType") String entryType,
                                         @Param("prefix") String prefix,
                                         @Param("prefixLength") int prefixLength);

    List<AccountJournalEntry> findByReferenceNumberAndReferenceType(String referenceNumber, String referenceType);

    @Query("SELECT j FROM AccountJournalEntry j WHERE " +
            "(:entryType IS NULL OR j.entryType = :entryType) AND " +
            "(:status IS NULL OR j.status = :status) AND " +
            "(:startDate IS NULL OR j.entryDate >= :startDate) AND " +
            "(:endDate IS NULL OR j.entryDate <= :endDate) AND " +
            "(:stakeholderId IS NULL OR j.accountStakeholders.id = :stakeholderId)")
    Page<AccountJournalEntry> searchJournalEntries(
            @Param("entryType") String entryType,
            @Param("status") String status,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("stakeholderId") Integer stakeholderId,
            Pageable pageable
    );
}