package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountJournalEntryDTO;
import com.asg.hb.accounts.dto.AccountJournalEntryLineDTO;
import com.asg.hb.accounts.model.AccountJournalEntry;
import com.asg.hb.accounts.model.AccountJournalEntryLines;
import com.asg.hb.accounts.model.AccountStakeholders;
import com.asg.hb.accounts.model.ChartOfAccounts;
import com.asg.hb.accounts.repository.*;
import com.asg.hb.hrm.repository.HrmEmployeesRepository;
import com.asg.hb.sales.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountJournalEntryServiceImpl implements AccountJournalEntryService {

    private final AccountJournalEntryRepository journalEntryRepository;
    private final AccountJournalEntryLinesRepository journalEntryLinesRepository;
    private final AccountStakeholdersRepository stakeholdersRepository;
    private final ChartOfAccountsRepository chartOfAccountsRepository;
    private final AccountSubsidiaryRepository subsidiaryRepository;
    private final SetupDivisionsRepository divisionsRepository;
    private final SetupAreasRepository areasRepository;
    private final SetupMarketsRepository marketsRepository;
    private final HrmEmployeesRepository employeesRepository;

    @Override
    public List<AccountJournalEntryDTO> getAllJournalEntries() {
        return journalEntryRepository.findAll(Sort.by(Sort.Direction.DESC, "entryDate", "code"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AccountJournalEntryDTO> getAllJournalEntriesPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "entryDate", "code"));
        return journalEntryRepository.findAll(pageable).map(this::convertToDTO);
    }

    @Override
    public Page<AccountJournalEntryDTO> getJournalEntriesByEntryType(String entryType, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "entryDate", "code"));
        return journalEntryRepository.findByEntryType(entryType, pageable).map(this::convertToDTO);
    }

    @Override
    public Page<AccountJournalEntryDTO> getJournalEntriesByStatus(String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "entryDate", "code"));
        return journalEntryRepository.findByStatus(status, pageable).map(this::convertToDTO);
    }

    @Override
    public Page<AccountJournalEntryDTO> searchJournalEntries(String entryType, String status,
                                                             LocalDate startDate, LocalDate endDate,
                                                             Integer stakeholderId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "entryDate", "code"));
        return journalEntryRepository.searchJournalEntries(
                entryType, status, startDate, endDate, stakeholderId, pageable
        ).map(this::convertToDTO);
    }

    @Override
    public AccountJournalEntryDTO getJournalEntryById(Integer id) {
        AccountJournalEntry entry = journalEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Journal entry not found with id: " + id));
        return convertToDTO(entry);
    }

    @Override
    @Transactional
    public AccountJournalEntryDTO createJournalEntry(AccountJournalEntryDTO dto) {
        // Validate balanced entry
        if (!validateBalancedEntry(dto)) {
            throw new RuntimeException("Journal entry is not balanced. Debit and Credit totals must match.");
        }

        AccountJournalEntry entry = new AccountJournalEntry();

        // Set header fields
        entry.setCode(dto.getCode() != null && !dto.getCode().isEmpty()
                ? dto.getCode()
                : generateNextCode(dto.getEntryType()));
        entry.setEntryDate(dto.getEntryDate());
        entry.setDocumentDate(dto.getDocumentDate());
        entry.setEntryType(dto.getEntryType());
        entry.setReferenceNumber(dto.getReferenceNumber());
        entry.setReferenceType(dto.getReferenceType());
        entry.setDescription(dto.getDescription());
        entry.setPartyType(dto.getPartyType());
        entry.setCostCenter(dto.getCostCenter());
        entry.setStatus(dto.getStatus() != null ? dto.getStatus() : "DRAFT");

        // Set header stakeholder
        AccountStakeholders headerStakeholder = null;
        if (dto.getStackHolderId() != null) {
            headerStakeholder = stakeholdersRepository.findById(dto.getStackHolderId().longValue())
                    .orElse(null);
            entry.setAccountStakeholders(headerStakeholder);
        }

        if (dto.getApproverId() != null) {
            entry.setHrmEmployees(employeesRepository.findById(dto.getApproverId()).orElse(null));
        }

        // Convert and add lines
        for (AccountJournalEntryLineDTO lineDTO : dto.getLines()) {
            AccountJournalEntryLines line = convertLineToEntity(lineDTO);

            // **NEW: If line doesn't have stakeholder, use header stakeholder**
            if (line.getAccountStakeholders() == null && headerStakeholder != null) {
                line.setAccountStakeholders(headerStakeholder);

                // Populate location from header stakeholder
                populateLocationFromStakeholder(line, headerStakeholder.getId());
            }

            entry.addLine(line);
        }

        // Calculate totals
        BigDecimal totalDebit = dto.getLines().stream()
                .map(AccountJournalEntryLineDTO::getDebitAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCredit = dto.getLines().stream()
                .map(AccountJournalEntryLineDTO::getCreditAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        entry.setTotalDebit(totalDebit);
        entry.setTotalCredit(totalCredit);

        // Save entry with lines
        AccountJournalEntry savedEntry = journalEntryRepository.save(entry);

        return convertToDTO(savedEntry);
    }

    @Override
    @Transactional
    public AccountJournalEntryDTO updateJournalEntry(Integer id, AccountJournalEntryDTO dto) {
        AccountJournalEntry existingEntry = journalEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Journal entry not found with id: " + id));

        // Check if can edit
        if (!canEdit(id)) {
            throw new RuntimeException("Cannot edit journal entry with status: " + existingEntry.getStatus());
        }

        // Validate balanced entry
        if (!validateBalancedEntry(dto)) {
            throw new RuntimeException("Journal entry is not balanced. Debit and Credit totals must match.");
        }

        // **Check if stakeholder has changed**
        Long oldStakeholderId = existingEntry.getAccountStakeholders() != null
                ? existingEntry.getAccountStakeholders().getId()
                : null;
        Long newStakeholderId = dto.getStackHolderId() != null
                ? dto.getStackHolderId().longValue()
                : null;
        boolean stakeholderChanged = !java.util.Objects.equals(oldStakeholderId, newStakeholderId);

        // Update header fields
        existingEntry.setEntryDate(dto.getEntryDate());
        existingEntry.setDocumentDate(dto.getDocumentDate());
        existingEntry.setEntryType(dto.getEntryType());
        existingEntry.setReferenceNumber(dto.getReferenceNumber());
        existingEntry.setReferenceType(dto.getReferenceType());
        existingEntry.setDescription(dto.getDescription());
        existingEntry.setPartyType(dto.getPartyType());
        existingEntry.setCostCenter(dto.getCostCenter());

        // Update stakeholder
        AccountStakeholders headerStakeholder = null;
        if (dto.getStackHolderId() != null) {
            headerStakeholder = stakeholdersRepository.findById(dto.getStackHolderId().longValue())
                    .orElse(null);
            existingEntry.setAccountStakeholders(headerStakeholder);
        } else {
            existingEntry.setAccountStakeholders(null);
        }

        // Remove old lines
        existingEntry.getLines().clear();
        journalEntryLinesRepository.flush();

        // Add new lines
        for (AccountJournalEntryLineDTO lineDTO : dto.getLines()) {
            AccountJournalEntryLines line = convertLineToEntity(lineDTO);

            // **If line doesn't have stakeholder, use header stakeholder**
            if (line.getAccountStakeholders() == null && headerStakeholder != null) {
                line.setAccountStakeholders(headerStakeholder);

                // Populate location from header stakeholder
                populateLocationFromStakeholder(line, headerStakeholder.getId());
            }
            // **If stakeholder changed and line had old stakeholder, update to new one**
            else if (stakeholderChanged && headerStakeholder != null &&
                    line.getAccountStakeholders() != null &&
                    oldStakeholderId != null &&
                    line.getAccountStakeholders().getId().equals(oldStakeholderId)) {
                // This line was using the old header stakeholder, update it
                line.setAccountStakeholders(headerStakeholder);
                populateLocationFromStakeholder(line, headerStakeholder.getId());
            }

            existingEntry.addLine(line);
        }

        // Calculate totals
        BigDecimal totalDebit = dto.getLines().stream()
                .map(AccountJournalEntryLineDTO::getDebitAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCredit = dto.getLines().stream()
                .map(AccountJournalEntryLineDTO::getCreditAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        existingEntry.setTotalDebit(totalDebit);
        existingEntry.setTotalCredit(totalCredit);

        AccountJournalEntry updatedEntry = journalEntryRepository.save(existingEntry);
        return convertToDTO(updatedEntry);
    }

    @Override
    @Transactional
    public void deleteJournalEntry(Integer id) {
        AccountJournalEntry entry = journalEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Journal entry not found with id: " + id));

        if (!canDelete(id)) {
            throw new RuntimeException("Cannot delete journal entry with status: " + entry.getStatus());
        }

        journalEntryRepository.deleteById(id);
    }

    @Override
    public String generateNextCode(String entryType) {
        String prefix = switch (entryType.toUpperCase()) {
            case "SALE" -> "JE-SAL-";
            case "PURCHASE" -> "JE-PUR-";
            case "PAYMENT" -> "JE-PAY-";
            case "RECEIPT" -> "JE-REC-";
            case "GENERAL" -> "JE-GEN-";
            case "JOURNAL" -> "JE-JNL-";
            default -> "JE-OTH-";
        };

        Integer maxNumber = journalEntryRepository.findMaxCodeNumberByEntryType(
                entryType, prefix, prefix.length()
        );

        int nextNumber = (maxNumber != null ? maxNumber : 0) + 1;
        return prefix + String.format("%06d", nextNumber);
    }

    @Override
    @Transactional
    public AccountJournalEntryDTO postJournalEntry(Integer id, Integer approverId) {
        AccountJournalEntry entry = journalEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Journal entry not found with id: " + id));

        if (!"DRAFT".equals(entry.getStatus())) {
            throw new RuntimeException("Only DRAFT entries can be posted");
        }

        entry.setStatus("POSTED");
        if (approverId != null) {
            entry.setHrmEmployees(employeesRepository.findById(Long.valueOf(approverId)).orElse(null));
        }

        return convertToDTO(journalEntryRepository.save(entry));
    }

    @Override
    @Transactional
    public AccountJournalEntryDTO approveJournalEntry(Integer id, Integer approverId) {
        AccountJournalEntry entry = journalEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Journal entry not found with id: " + id));

        if (!"POSTED".equals(entry.getStatus())) {
            throw new RuntimeException("Only POSTED entries can be approved");
        }

        entry.setStatus("APPROVED");
        if (approverId != null) {
            entry.setHrmEmployees(employeesRepository.findById(Long.valueOf(approverId)).orElse(null));
        }

        return convertToDTO(journalEntryRepository.save(entry));
    }

    @Override
    @Transactional
    public AccountJournalEntryDTO rejectJournalEntry(Integer id) {
        AccountJournalEntry entry = journalEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Journal entry not found with id: " + id));

        if ("APPROVED".equals(entry.getStatus()) || "VOID".equals(entry.getStatus())) {
            throw new RuntimeException("Cannot reject APPROVED or VOID entries");
        }

        entry.setStatus("REJECTED");
        return convertToDTO(journalEntryRepository.save(entry));
    }

    @Override
    @Transactional
    public AccountJournalEntryDTO voidJournalEntry(Integer id) {
        AccountJournalEntry entry = journalEntryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Journal entry not found with id: " + id));

        if ("VOID".equals(entry.getStatus())) {
            throw new RuntimeException("Entry is already void");
        }

        entry.setStatus("VOID");
        return convertToDTO(journalEntryRepository.save(entry));
    }

    @Override
    public boolean validateBalancedEntry(AccountJournalEntryDTO dto) {
        BigDecimal totalDebit = dto.getLines().stream()
                .map(AccountJournalEntryLineDTO::getDebitAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCredit = dto.getLines().stream()
                .map(AccountJournalEntryLineDTO::getCreditAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalDebit.compareTo(totalCredit) == 0;
    }

    @Override
    public boolean canEdit(Integer id) {
        AccountJournalEntry entry = journalEntryRepository.findById(id).orElse(null);
        if (entry == null) return false;
        return "DRAFT".equals(entry.getStatus()) || "REJECTED".equals(entry.getStatus());
    }

    @Override
    public boolean canDelete(Integer id) {
        AccountJournalEntry entry = journalEntryRepository.findById(id).orElse(null);
        if (entry == null) return false;
        return "DRAFT".equals(entry.getStatus()) || "REJECTED".equals(entry.getStatus());
    }

    // Conversion methods
    private AccountJournalEntryDTO convertToDTO(AccountJournalEntry entry) {
        if (entry == null) return null;

        List<AccountJournalEntryLineDTO> lineDTOs = entry.getLines().stream()
                .map(this::convertLineToDTO)
                .collect(Collectors.toList());

        return new AccountJournalEntryDTO(
                entry.getId(),
                entry.getCode(),
                entry.getEntryDate(),
                entry.getDocumentDate(),
                entry.getEntryType(),
                entry.getReferenceNumber(),
                entry.getReferenceType(),
                entry.getDescription(),
                entry.getAccountStakeholders() != null ? entry.getAccountStakeholders().getId() : null,
                entry.getAccountStakeholders() != null ? entry.getAccountStakeholders().getBusinessName() : null,
                entry.getAccountStakeholders() != null ? entry.getAccountStakeholders().getCode() : null,
                entry.getPartyType(),
                entry.getCostCenter(),
                entry.getTotalDebit(),
                entry.getTotalCredit(),
                entry.getStatus(),
                entry.getHrmEmployees() != null ? entry.getHrmEmployees().getId() : null,
                entry.getHrmEmployees() != null ? entry.getHrmEmployees().getName() : null,
                lineDTOs,
                entry.getCreatedAt(),
                entry.getCreatedBy(),
                entry.getUpdatedAt(),
                entry.getUpdatedBy()
        );
    }

    private AccountJournalEntryLineDTO convertLineToDTO(AccountJournalEntryLines line) {
        if (line == null) return null;

        return new AccountJournalEntryLineDTO(
                line.getId(),
                line.getJournalEntry() != null ? line.getJournalEntry().getId() : null,
                line.getLineNumber(),
                line.getEntryDate(),
                line.getChartOfAccountsAccountLedgerType() != null ? line.getChartOfAccountsAccountLedgerType().getId() : null,
                line.getChartOfAccountsAccountLedgerType() != null ? line.getChartOfAccountsAccountLedgerType().getAccountCode() : null,
                line.getChartOfAccountsAccountLedgerType() != null ? line.getChartOfAccountsAccountLedgerType().getAccountName() : null,
                line.getChartOfAccountsAccountGroup() != null ? line.getChartOfAccountsAccountGroup().getId() : null,
                line.getChartOfAccountsAccountGroup() != null ? line.getChartOfAccountsAccountGroup().getAccountCode() : null,
                line.getChartOfAccountsAccountGroup() != null ? line.getChartOfAccountsAccountGroup().getAccountName() : null,
                line.getChartOfAccountsAccountSubgroup() != null ? line.getChartOfAccountsAccountSubgroup().getId() : null,
                line.getChartOfAccountsAccountSubgroup() != null ? line.getChartOfAccountsAccountSubgroup().getAccountCode() : null,
                line.getChartOfAccountsAccountSubgroup() != null ? line.getChartOfAccountsAccountSubgroup().getAccountName() : null,
                line.getChartOfAccountsAccountLedger() != null ? line.getChartOfAccountsAccountLedger().getId() : null,
                line.getChartOfAccountsAccountLedger() != null ? line.getChartOfAccountsAccountLedger().getAccountCode() : null,
                line.getChartOfAccountsAccountLedger() != null ? line.getChartOfAccountsAccountLedger().getAccountName() : null,
                line.getChartOfAccountsAccountSubledger() != null ? line.getChartOfAccountsAccountSubledger().getId() : null,
                line.getChartOfAccountsAccountSubledger() != null ? line.getChartOfAccountsAccountSubledger().getAccountCode() : null,
                line.getChartOfAccountsAccountSubledger() != null ? line.getChartOfAccountsAccountSubledger().getAccountName() : null,
                line.getAccountStakeholders() != null ? line.getAccountStakeholders().getId() : null,
                line.getAccountStakeholders() != null ? line.getAccountStakeholders().getBusinessName() : null,
                line.getAccountStakeholders() != null ? line.getAccountStakeholders().getCode() : null,
                line.getPartyType(),
                line.getSetupDivisions() != null ? line.getSetupDivisions().getId() : null,
                line.getSetupDivisions() != null ? line.getSetupDivisions().getName() : null,
                line.getSetupAreas() != null ? line.getSetupAreas().getId() : null,
                line.getSetupAreas() != null ? line.getSetupAreas().getName() : null,
                line.getSetupMarkets() != null ? line.getSetupMarkets().getId() : null,
                line.getSetupMarkets() != null ? line.getSetupMarkets().getName() : null,
                line.getAccountSubsidiary() != null ? line.getAccountSubsidiary().getId() : null,
                line.getAccountSubsidiary() != null ? line.getAccountSubsidiary().getName() : null,
                line.getDescription(),
                line.getDebitAmount(),
                line.getCreditAmount(),
                line.getCostCenter()
        );
    }

    private AccountJournalEntry convertToEntity(AccountJournalEntryDTO dto) {
        if (dto == null) return null;

        AccountJournalEntry entry = new AccountJournalEntry();
        entry.setId(dto.getId());
        entry.setCode(dto.getCode());
        entry.setEntryDate(dto.getEntryDate());
        entry.setDocumentDate(dto.getDocumentDate());
        entry.setEntryType(dto.getEntryType());
        entry.setReferenceNumber(dto.getReferenceNumber());
        entry.setReferenceType(dto.getReferenceType());
        entry.setDescription(dto.getDescription());
        entry.setPartyType(dto.getPartyType());
        entry.setCostCenter(dto.getCostCenter());
        entry.setTotalDebit(dto.getTotalDebit());
        entry.setTotalCredit(dto.getTotalCredit());
        entry.setStatus(dto.getStatus() != null ? dto.getStatus() : "DRAFT");

        if (dto.getStackHolderId() != null) {
            entry.setAccountStakeholders(
                    stakeholdersRepository.findById(dto.getStackHolderId().longValue()).orElse(null)
            );
        }

        if (dto.getApproverId() != null) {
            entry.setHrmEmployees(employeesRepository.findById(dto.getApproverId()).orElse(null));
        }

        // Convert lines
        for (AccountJournalEntryLineDTO lineDTO : dto.getLines()) {
            AccountJournalEntryLines line = convertLineToEntity(lineDTO);
            entry.addLine(line);
        }

        return entry;
    }

    /**
     * UPDATED: Automatically populate hierarchy levels from Level 4 (Account Ledger)
     * No need for frontend to send level1, level2, level3 IDs
     */

    private AccountJournalEntryLines convertLineToEntity(AccountJournalEntryLineDTO dto) {
        if (dto == null) return null;

        AccountJournalEntryLines line = new AccountJournalEntryLines();
        line.setId(dto.getId());
        line.setLineNumber(dto.getLineNumber());
        line.setEntryDate(dto.getEntryDate());
        line.setDescription(dto.getDescription());
        line.setDebitAmount(dto.getDebitAmount());
        line.setCreditAmount(dto.getCreditAmount());
        line.setPartyType(dto.getPartyType());
        line.setCostCenter(dto.getCostCenter());

        // **Handle Level 4 (Account Ledger) and derive hierarchy**
        if (dto.getAccountLedgerId() != null) {
            ChartOfAccounts accountLedger = chartOfAccountsRepository.findById(dto.getAccountLedgerId())
                    .orElseThrow(() -> new RuntimeException("Account Ledger not found with id: " + dto.getAccountLedgerId()));

            line.setChartOfAccountsAccountLedger(accountLedger);

            // Derive hierarchy by traversing parents
            List<ChartOfAccounts> hierarchy = buildHierarchy(accountLedger);

            // Assign based on level
            for (ChartOfAccounts account : hierarchy) {
                switch (account.getLevel()) {
                    case 1 -> line.setChartOfAccountsAccountLedgerType(account);
                    case 2 -> line.setChartOfAccountsAccountGroup(account);
                    case 3 -> line.setChartOfAccountsAccountSubgroup(account);
                }
            }
        }

        // Handle Level 5 (Account Subledger)
        if (dto.getAccountSubledgerId() != null) {
            ChartOfAccounts accountSubledger = chartOfAccountsRepository.findById(dto.getAccountSubledgerId())
                    .orElseThrow(() -> new RuntimeException("Account Subledger not found with id: " + dto.getAccountSubledgerId()));

            line.setChartOfAccountsAccountSubledger(accountSubledger);

            // If Level 4 wasn't provided, derive from Level 5's parent
            if (dto.getAccountLedgerId() == null && accountSubledger.getParentCode() != null) {
                chartOfAccountsRepository.findByAccountCode(accountSubledger.getParentCode())
                        .ifPresent(parent -> {
                            line.setChartOfAccountsAccountLedger(parent);

                            // Build hierarchy from Level 4
                            List<ChartOfAccounts> hierarchy = buildHierarchy(parent);
                            for (ChartOfAccounts account : hierarchy) {
                                switch (account.getLevel()) {
                                    case 1 -> line.setChartOfAccountsAccountLedgerType(account);
                                    case 2 -> line.setChartOfAccountsAccountGroup(account);
                                    case 3 -> line.setChartOfAccountsAccountSubgroup(account);
                                }
                            }
                        });
            }
        }

        // **NEW: Auto-populate stakeholder and location from DTO or parent entry**
        // Priority: Line-level stakeholder > Header-level stakeholder
        if (dto.getStackHolderId() != null) {
            // Line has its own stakeholder
            line.setAccountStakeholders(
                    stakeholdersRepository.findById(dto.getStackHolderId().longValue()).orElse(null)
            );

            // Fetch and set location from this stakeholder
            populateLocationFromStakeholder(line, dto.getStackHolderId().longValue());
        }
        // Note: If no line-level stakeholder, it will be set from header in createJournalEntry/updateJournalEntry

        // Allow manual override of location if provided in DTO
        if (dto.getDivisionId() != null) {
            line.setSetupDivisions(divisionsRepository.findById(dto.getDivisionId()).orElse(null));
        }
        if (dto.getAreaId() != null) {
            line.setSetupAreas(areasRepository.findById(dto.getAreaId()).orElse(null));
        }
        if (dto.getMarketId() != null) {
            line.setSetupMarkets(marketsRepository.findById(dto.getMarketId()).orElse(null));
        }

        // Set subsidiary
        if (dto.getSubsidiaryId() != null) {
            line.setAccountSubsidiary(subsidiaryRepository.findById(dto.getSubsidiaryId()).orElse(null));
        }

        return line;
    }

    /**
     * Helper method to populate location (division, area, market) from stakeholder
     */
    private void populateLocationFromStakeholder(AccountJournalEntryLines line, Long stakeholderId) {
        stakeholdersRepository.findById(stakeholderId).ifPresent(stakeholder -> {
            if (stakeholder.getDivision() != null) {
                line.setSetupDivisions(stakeholder.getDivision());
            }
            if (stakeholder.getArea() != null) {
                line.setSetupAreas(stakeholder.getArea());
            }
            if (stakeholder.getMarket() != null) {
                line.setSetupMarkets(stakeholder.getMarket());
            }
        });
    }

    /**
     * Build hierarchy by traversing parent chain
     */
    private List<ChartOfAccounts> buildHierarchy(ChartOfAccounts account) {
        List<ChartOfAccounts> hierarchy = new ArrayList<>();
        ChartOfAccounts current = account;

        while (current != null && current.getParentCode() != null) {
            current = chartOfAccountsRepository.findByAccountCode(current.getParentCode()).orElse(null);
            if (current != null) {
                hierarchy.add(current);
            }
        }

        return hierarchy;
    }

    /**
     * Refresh location data for all lines based on header stakeholder
     * Useful when stakeholder is changed after lines are created
     */
    @Transactional
    public void refreshLineLocationsFromHeaderStakeholder(Integer journalEntryId) {
        AccountJournalEntry entry = journalEntryRepository.findById(journalEntryId)
                .orElseThrow(() -> new RuntimeException("Journal entry not found"));

        if (entry.getAccountStakeholders() == null) {
            return; // No stakeholder to sync from
        }

        Long stakeholderId = entry.getAccountStakeholders().getId();

        // Update all lines that don't have their own stakeholder
        for (AccountJournalEntryLines line : entry.getLines()) {
            if (line.getAccountStakeholders() == null) {
                line.setAccountStakeholders(entry.getAccountStakeholders());
            }

            // Refresh location data
            populateLocationFromStakeholder(line, stakeholderId);
        }

        journalEntryRepository.save(entry);
    }

}