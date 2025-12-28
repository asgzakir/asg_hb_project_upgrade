package com.asg.hb.accounts.repository;

import com.asg.hb.accounts.model.AccountJournalEntryLines;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AccountJournalEntryLinesRepository extends JpaRepository<AccountJournalEntryLines, Integer> {

    List<AccountJournalEntryLines> findByJournalEntryId(Integer journalEntryId);

    List<AccountJournalEntryLines> findByJournalEntryIdOrderByLineNumber(Integer journalEntryId);

    List<AccountJournalEntryLines> findByAccountStakeholdersId(Integer stakeholderId);

    List<AccountJournalEntryLines> findByChartOfAccountsAccountLedgerId(Integer accountLedgerId);

    List<AccountJournalEntryLines> findByChartOfAccountsAccountSubledgerId(Integer accountSubledgerId);

    List<AccountJournalEntryLines> findByEntryDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT l FROM AccountJournalEntryLines l WHERE " +
            "l.chartOfAccountsAccountSubledger.id = :subledgerId AND " +
            "l.entryDate BETWEEN :startDate AND :endDate " +
            "ORDER BY l.entryDate, l.lineNumber")
    List<AccountJournalEntryLines> findLedgerTransactions(
            @Param("subledgerId") Integer subledgerId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    void deleteByJournalEntryId(Integer journalEntryId);
}