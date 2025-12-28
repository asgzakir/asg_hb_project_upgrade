package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountJournalEntryDTO;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface AccountJournalEntryService {

    // Basic CRUD operations
    List<AccountJournalEntryDTO> getAllJournalEntries();

    AccountJournalEntryDTO getJournalEntryById(Integer id);

    AccountJournalEntryDTO createJournalEntry(AccountJournalEntryDTO dto);

    AccountJournalEntryDTO updateJournalEntry(Integer id, AccountJournalEntryDTO dto);

    void deleteJournalEntry(Integer id);

    // Pagination
    Page<AccountJournalEntryDTO> getAllJournalEntriesPaginated(int page, int size);

    Page<AccountJournalEntryDTO> getJournalEntriesByEntryType(String entryType, int page, int size);

    Page<AccountJournalEntryDTO> getJournalEntriesByStatus(String status, int page, int size);

    Page<AccountJournalEntryDTO> searchJournalEntries(
            String entryType,
            String status,
            LocalDate startDate,
            LocalDate endDate,
            Integer stakeholderId,
            int page,
            int size
    );

    // Code generation
    String generateNextCode(String entryType);

    // Approval operations
    AccountJournalEntryDTO postJournalEntry(Integer id, Integer approverId);

    AccountJournalEntryDTO approveJournalEntry(Integer id, Integer approverId);

    AccountJournalEntryDTO rejectJournalEntry(Integer id);

    AccountJournalEntryDTO voidJournalEntry(Integer id);

    // Validation
    boolean validateBalancedEntry(AccountJournalEntryDTO dto);

    boolean canEdit(Integer id);

    boolean canDelete(Integer id);
}