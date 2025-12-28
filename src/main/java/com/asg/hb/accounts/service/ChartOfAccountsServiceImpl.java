package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountHierarchyDTO;
import com.asg.hb.accounts.dto.ChartOfAccountsDTO;
import com.asg.hb.accounts.repository.ChartOfAccountsRepository;
import com.asg.hb.accounts.model.ChartOfAccounts;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ChartOfAccountsServiceImpl implements ChartOfAccountsService {

    private final ChartOfAccountsRepository accountRepository;

    @Override
    public List<ChartOfAccounts> getAllAccounts() {
        return accountRepository.findAll(Sort.by(Sort.Direction.ASC, "accountCode"));
    }

    @Override
    public ChartOfAccounts getAccountById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));
    }

    @Override
    public ChartOfAccounts getAccountByCode(String accountCode) {
        return accountRepository.findByAccountCode(accountCode)
                .orElseThrow(() -> new RuntimeException("Account not found with code: " + accountCode));
    }

    @Override
    public ChartOfAccounts saveAccount(ChartOfAccounts account) {
        return accountRepository.save(account);
    }

    @Override
    public void deleteAccount(Long id) {
        ChartOfAccounts account = getAccountById(id);

        // Check if account has children
        if (accountRepository.hasChildren(account.getAccountCode())) {
            throw new RuntimeException("Cannot delete account with children. Please delete child accounts first.");
        }

        accountRepository.deleteById(id);
    }

    @Override
    public List<ChartOfAccountsDTO> getAllChartOfAccountsDTO() {
        return accountRepository.findAll(Sort.by(Sort.Direction.ASC, "accountCode"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ChartOfAccountsDTO> getAllAccountsDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "accountCode"));
        Page<ChartOfAccounts> accountPage = accountRepository.findAll(pageable);
        return accountPage.map(this::convertToDTO);
    }

    @Override
    public ChartOfAccountsDTO getAccountDTOById(Long id) {
        ChartOfAccounts account = getAccountById(id);
        return convertToDTO(account);
    }

    @Override
    public ChartOfAccountsDTO getAccountDTOByCode(String accountCode) {
        ChartOfAccounts account = getAccountByCode(accountCode);
        return convertToDTO(account);
    }

    @Override
    public ChartOfAccountsDTO createAccount(ChartOfAccountsDTO accountDTO) {
        // Validate account code uniqueness
        if (accountRepository.findByAccountCode(accountDTO.getAccountCode()).isPresent()) {
            throw new RuntimeException("Account code already exists: " + accountDTO.getAccountCode());
        }

        // Set parent_code to null if empty
        if (accountDTO.getParentCode() != null && accountDTO.getParentCode().trim().isEmpty()) {
            accountDTO.setParentCode(null);
        }

        // Set default values
        if (accountDTO.getLedgerType() == null || accountDTO.getLedgerType().trim().isEmpty()) {
            accountDTO.setLedgerType("General Ledger");
        }
        if (accountDTO.getIsSystem() == null) {
            accountDTO.setIsSystem(false);
        }

        // Set level based on parent
        if (accountDTO.getParentCode() != null && !accountDTO.getParentCode().isEmpty()) {
            ChartOfAccounts parent = getAccountByCode(accountDTO.getParentCode());
            accountDTO.setLevel(parent.getLevel() + 1);
        } else {
            accountDTO.setLevel(1);
        }

        ChartOfAccounts account = convertToEntity(accountDTO);
        ChartOfAccounts savedAccount = accountRepository.save(account);
        return convertToDTO(savedAccount);
    }

    @Override
    public ChartOfAccountsDTO updateAccount(Long id, ChartOfAccountsDTO accountDTO) {
        ChartOfAccounts existingAccount = getAccountById(id);

        // Set parent_code to null if empty
        if (accountDTO.getParentCode() != null && accountDTO.getParentCode().trim().isEmpty()) {
            accountDTO.setParentCode(null);
        }

        // Update fields
        existingAccount.setAccountCode(accountDTO.getAccountCode());
        existingAccount.setAccountName(accountDTO.getAccountName());
        existingAccount.setAccountType(accountDTO.getAccountType());
        existingAccount.setParentCode(accountDTO.getParentCode());
        existingAccount.setIsHeader(accountDTO.getIsHeader() != null ? accountDTO.getIsHeader() : false);
        existingAccount.setIsControlAccount(accountDTO.getIsControlAccount() != null ? accountDTO.getIsControlAccount() : false);
        existingAccount.setControlAccountType(accountDTO.getControlAccountType());
        existingAccount.setNormalBalance(accountDTO.getNormalBalance());
        existingAccount.setOpeningBalance(accountDTO.getOpeningBalance());
        existingAccount.setCurrentBalance(accountDTO.getCurrentBalance());
        existingAccount.setDescription(accountDTO.getDescription());
        existingAccount.setIsActive(accountDTO.getIsActive() != null ? accountDTO.getIsActive() : true);
        existingAccount.setDisplayOrder(accountDTO.getDisplayOrder());
        existingAccount.setLedgerType(accountDTO.getLedgerType() != null && !accountDTO.getLedgerType().trim().isEmpty()
                ? accountDTO.getLedgerType() : "General Ledger");
        existingAccount.setIsSystem(accountDTO.getIsSystem() != null ? accountDTO.getIsSystem() : false);

        // Update level if parent changed
        if (accountDTO.getParentCode() != null && !accountDTO.getParentCode().isEmpty()) {
            ChartOfAccounts parent = getAccountByCode(accountDTO.getParentCode());
            existingAccount.setLevel(parent.getLevel() + 1);
        } else {
            existingAccount.setLevel(1);
        }

        ChartOfAccounts updatedAccount = accountRepository.save(existingAccount);
        return convertToDTO(updatedAccount);
    }

    @Override
    public List<ChartOfAccountsDTO> getAccountTreeStructure() {
        List<ChartOfAccounts> rootAccounts = accountRepository.findByParentCodeIsNullOrderByDisplayOrderAsc();
        return rootAccounts.stream()
                .map(this::buildAccountTreeNode)
                .collect(Collectors.toList());
    }

    @Override
    public List<ChartOfAccountsDTO> getRootAccounts() {
        return accountRepository.findByParentCodeIsNullOrderByDisplayOrderAsc()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ChartOfAccountsDTO> getChildAccounts(String parentCode) {
        return accountRepository.findActiveChildrenByParentCode(parentCode)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ChartOfAccountsDTO buildAccountTreeNode(ChartOfAccounts account) {
        ChartOfAccountsDTO dto = convertToDTO(account);

        // Recursively build children
        List<ChartOfAccounts> children = accountRepository.findActiveChildrenByParentCode(account.getAccountCode());
        if (!children.isEmpty()) {
            List<ChartOfAccountsDTO> childDTOs = children.stream()
                    .map(this::buildAccountTreeNode)
                    .collect(Collectors.toList());
            dto.setChildren(childDTOs);
            dto.setHasChildren(true);
        } else {
            dto.setHasChildren(false);
        }

        return dto;
    }

    @Override
    public boolean hasChildren(String accountCode) {
        return accountRepository.hasChildren(accountCode);
    }

    @Override
    public List<ChartOfAccountsDTO> getLeafAccounts() {
        return accountRepository.findAllLeafAccounts()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ChartOfAccountsDTO> getAccountsByLevel(Integer level) {
        return accountRepository.findByLevel(level)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

/**
For custom generation code below method is working fine. Due to auto generation this method will be off from today 12.06.2028
 */

//    @Override
//    public String generateAccountCode(String parentCode) {
//        if (parentCode == null || parentCode.isEmpty()) {
//            // Generate root level code
//            List<ChartOfAccounts> rootAccounts = accountRepository.findByParentCodeIsNullOrderByDisplayOrderAsc();
//            if (rootAccounts.isEmpty()) {
//                return "1000000000"; // First root account
//            }
//            String lastCode = rootAccounts.get(rootAccounts.size() - 1).getAccountCode();
//            long nextCode = Long.parseLong(lastCode) + 1000000000L;
//            return String.valueOf(nextCode);
//        } else {
//            // Generate child code
//            List<ChartOfAccounts> siblings = accountRepository.findByParentCodeOrderByDisplayOrderAsc(parentCode);
//            if (siblings.isEmpty()) {
//                return String.valueOf(Long.parseLong(parentCode) + 10000000L);
//            }
//            String lastCode = siblings.get(siblings.size() - 1).getAccountCode();
//            long nextCode = Long.parseLong(lastCode) + 1;
//            return String.valueOf(nextCode);
//        }
//    }

    @Override
    public String generateAccountCode(String parentCode) {
        if (parentCode == null || parentCode.isEmpty()) {
            // Generate Level-1 code (format: X000000000)
            List<ChartOfAccounts> rootAccounts = accountRepository.findByParentCodeIsNullOrderByDisplayOrderAsc();
            if (rootAccounts.isEmpty()) {
                return "1000000000"; // First root account
            }
            String lastCode = rootAccounts.get(rootAccounts.size() - 1).getAccountCode();
            long nextCode = Long.parseLong(lastCode) + 1000000000L;
            return String.valueOf(nextCode);
        }

        // Get parent account to determine its level
        ChartOfAccounts parent = getAccountByCode(parentCode);
        int parentLevel = parent.getLevel();

        // Get siblings at the same level under this parent
        List<ChartOfAccounts> siblings = accountRepository.findByParentCodeOrderByDisplayOrderAsc(parentCode);

        if (siblings.isEmpty()) {
            // First child of this parent
            return generateFirstChild(parentCode, parentLevel);
        }

        // Get the last sibling and increment
        String lastCode = siblings.get(siblings.size() - 1).getAccountCode();
        return incrementCode(lastCode, parentLevel + 1);
    }

    /**
     * Generates the first child code for a given parent
     * Uses the parent's stored level value from database
     */
    private String generateFirstChild(String parentCode, int parentLevel) {
        long parentValue = Long.parseLong(parentCode);
        long increment;

        switch (parentLevel) {
            case 1: // Level-1 -> Level-2: add 10000000
                increment = 10000000L;
                break;
            case 2: // Level-2 -> Level-3: add 100000
                increment = 100000L;
                break;
            case 3: // Level-3 -> Level-4: add 1000
                increment = 1000L;
                break;
            case 4: // Level-4 -> Level-5: add 1
                increment = 1L;
                break;
            default:
                throw new IllegalArgumentException("Maximum hierarchy level (5) reached");
        }

        return String.valueOf(parentValue + increment);
    }

    /**
     * Increments the code at the current level
     * Uses the stored level value from database
     */
    private String incrementCode(String lastCode, int currentLevel) {
        long codeValue = Long.parseLong(lastCode);
        long increment;

        switch (currentLevel) {
            case 2: // Level-2 increment: 10000000
                increment = 10000000L;
                break;
            case 3: // Level-3 increment: 100000
                increment = 100000L;
                break;
            case 4: // Level-4 increment: 1000
                increment = 1000L;
                break;
            case 5: // Level-5 increment: 1
                increment = 1L;
                break;
            default:
                throw new IllegalArgumentException("Invalid level for code generation");
        }

        return String.valueOf(codeValue + increment);
    }

    @Override
    public void toggleMenuStatus(Long id) {
        ChartOfAccounts chartOfAccounts = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Menu not found with id: " + id));
        chartOfAccounts.setIsActive(!chartOfAccounts.getIsActive());
        accountRepository.save(chartOfAccounts);
    }

    // Complete ChartOfAccountsServiceImpl with proper hierarchy handling

    @Override
    public List<ChartOfAccountsDTO> getAccountsByLevelAndParent(Integer level, Integer parentId) {
        List<ChartOfAccounts> accounts;

        if (parentId == null || parentId == 0) {
            accounts = accountRepository.findByLevelOrderByAccountCodeAsc(level);
        } else {
            ChartOfAccounts parent = accountRepository.findById(parentId.longValue())
                    .orElseThrow(() -> new RuntimeException("Parent account not found"));
            accounts = accountRepository.findByParentCodeAndLevel(parent.getAccountCode(), level);
        }

        return accounts.stream()
                .filter(account -> account.getIsActive() != null && account.getIsActive())
                .map(this::convertToDTOWithFullHierarchy)
                .collect(Collectors.toList());
    }

    @Override
    public AccountHierarchyDTO getAccountHierarchy(Long accountId) {
        ChartOfAccounts account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        return buildCompleteHierarchy(account);
    }

    /**
     * Build complete hierarchy for an account by traversing up the parent chain
     */
    private AccountHierarchyDTO buildCompleteHierarchy(ChartOfAccounts account) {
        AccountHierarchyDTO hierarchy = new AccountHierarchyDTO();

        // Store accounts at each level as we traverse up
        ChartOfAccounts level5Account = null;
        ChartOfAccounts level4Account = null;
        ChartOfAccounts level3Account = null;
        ChartOfAccounts level2Account = null;
        ChartOfAccounts level1Account = null;

        ChartOfAccounts current = account;

        // First, identify what level the current account is at and assign accordingly
        switch (current.getLevel()) {
            case 5:
                level5Account = current;
                break;
            case 4:
                level4Account = current;
                break;
            case 3:
                level3Account = current;
                break;
            case 2:
                level2Account = current;
                break;
            case 1:
                level1Account = current;
                break;
        }

        // Traverse up the parent chain to get all ancestor levels
        while (current.getParentCode() != null && !current.getParentCode().isEmpty()) {
            Optional<ChartOfAccounts> parentOpt = accountRepository.findByAccountCode(current.getParentCode());
            if (!parentOpt.isPresent()) {
                break;
            }

            ChartOfAccounts parent = parentOpt.get();

            switch (parent.getLevel()) {
                case 4:
                    if (level4Account == null) level4Account = parent;
                    break;
                case 3:
                    if (level3Account == null) level3Account = parent;
                    break;
                case 2:
                    if (level2Account == null) level2Account = parent;
                    break;
                case 1:
                    if (level1Account == null) level1Account = parent;
                    break;
            }

            current = parent;
        }

        // Now populate the hierarchy DTO with all found levels
        if (level1Account != null) {
            hierarchy.setLevel1Id(level1Account.getId());
            hierarchy.setLevel1Code(level1Account.getAccountCode());
            hierarchy.setLevel1Name(level1Account.getAccountName());
        }

        if (level2Account != null) {
            hierarchy.setLevel2Id(level2Account.getId());
            hierarchy.setLevel2Code(level2Account.getAccountCode());
            hierarchy.setLevel2Name(level2Account.getAccountName());
        }

        if (level3Account != null) {
            hierarchy.setLevel3Id(level3Account.getId());
            hierarchy.setLevel3Code(level3Account.getAccountCode());
            hierarchy.setLevel3Name(level3Account.getAccountName());
        }

        if (level4Account != null) {
            hierarchy.setLevel4Id(level4Account.getId());
            hierarchy.setLevel4Code(level4Account.getAccountCode());
            hierarchy.setLevel4Name(level4Account.getAccountName());
        }

        if (level5Account != null) {
            hierarchy.setLevel5Id(level5Account.getId());
            hierarchy.setLevel5Code(level5Account.getAccountCode());
            hierarchy.setLevel5Name(level5Account.getAccountName());
        }

        return hierarchy;
    }

    /**
     * Convert ChartOfAccounts to DTO with complete hierarchy information
     */
    private ChartOfAccountsDTO convertToDTOWithFullHierarchy(ChartOfAccounts account) {
        if (account == null) {
            return null;
        }

        ChartOfAccountsDTO dto = ChartOfAccountsDTO.builder()
                .id(account.getId())
                .accountCode(account.getAccountCode())
                .accountName(account.getAccountName())
                .accountType(account.getAccountType())
                .parentCode(account.getParentCode())
                .level(account.getLevel())
                .isHeader(account.getIsHeader() != null ? account.getIsHeader() : false)
                .isControlAccount(account.getIsControlAccount() != null ? account.getIsControlAccount() : false)
                .controlAccountType(account.getControlAccountType())
                .normalBalance(account.getNormalBalance())
                .openingBalance(account.getOpeningBalance())
                .currentBalance(account.getCurrentBalance())
                .description(account.getDescription())
                .isActive(account.getIsActive() != null ? account.getIsActive() : true)
                .displayOrder(account.getDisplayOrder())
                .ledgerType(account.getLedgerType() != null ? account.getLedgerType() : "General Ledger")
                .isSystem(account.getIsSystem() != null ? account.getIsSystem() : false)
                .build();

        // Set parent name if exists
        if (account.getParentCode() != null) {
            accountRepository.findByAccountCode(account.getParentCode())
                    .ifPresent(parent -> dto.setParentName(parent.getAccountName()));
        }

        // Check if account has children
        boolean hasChildren = accountRepository.hasChildren(account.getAccountCode());
        dto.setHasChildren(hasChildren);

        // Build complete hierarchy
        AccountHierarchyDTO hierarchy = buildCompleteHierarchy(account);

        // Set hierarchy IDs in DTO
        dto.setLevel1Id(hierarchy.getLevel1Id());
        dto.setLevel1Code(hierarchy.getLevel1Code());
        dto.setLevel1Name(hierarchy.getLevel1Name());

        dto.setLevel2Id(hierarchy.getLevel2Id());
        dto.setLevel2Code(hierarchy.getLevel2Code());
        dto.setLevel2Name(hierarchy.getLevel2Name());

        dto.setLevel3Id(hierarchy.getLevel3Id());
        dto.setLevel3Code(hierarchy.getLevel3Code());
        dto.setLevel3Name(hierarchy.getLevel3Name());

        dto.setLevel4Id(hierarchy.getLevel4Id());
        dto.setLevel4Code(hierarchy.getLevel4Code());
        dto.setLevel4Name(hierarchy.getLevel4Name());

        dto.setLevel5Id(hierarchy.getLevel5Id());
        dto.setLevel5Code(hierarchy.getLevel5Code());
        dto.setLevel5Name(hierarchy.getLevel5Name());

        return dto;
    }

    // Utility methods for conversion
    private ChartOfAccountsDTO convertToDTO(ChartOfAccounts account) {
        if (account == null) {
            return null;
        }

        ChartOfAccountsDTO dto = ChartOfAccountsDTO.builder()
                .id(account.getId())
                .accountCode(account.getAccountCode())
                .accountName(account.getAccountName())
                .accountType(account.getAccountType())
                .parentCode(account.getParentCode())
                .level(account.getLevel())
                .isHeader(account.getIsHeader() != null ? account.getIsHeader() : false)
                .isControlAccount(account.getIsControlAccount() != null ? account.getIsControlAccount() : false)
                .controlAccountType(account.getControlAccountType())
                .normalBalance(account.getNormalBalance())
                .openingBalance(account.getOpeningBalance())
                .currentBalance(account.getCurrentBalance())
                .description(account.getDescription())
                .isActive(account.getIsActive() != null ? account.getIsActive() : true)
                .displayOrder(account.getDisplayOrder())
                .ledgerType(account.getLedgerType() != null ? account.getLedgerType() : "General Ledger")
                .isSystem(account.getIsSystem() != null ? account.getIsSystem() : false)
                .hasChildren(accountRepository.hasChildren(account.getAccountCode()))
                .build();

        // Set parent name if exists
        if (account.getParentCode() != null) {
            accountRepository.findByAccountCode(account.getParentCode())
                    .ifPresent(parent -> dto.setParentName(parent.getAccountName()));
        }

        return dto;
    }

    private ChartOfAccounts convertToEntity(ChartOfAccountsDTO dto) {
        if (dto == null) {
            return null;
        }

        // Convert empty strings to null for parent_code
        String parentCode = dto.getParentCode();
        if (parentCode != null && parentCode.trim().isEmpty()) {
            parentCode = null;
        }

        return ChartOfAccounts.builder()
                .id(dto.getId())
                .accountCode(dto.getAccountCode())
                .accountName(dto.getAccountName())
                .accountType(dto.getAccountType())
                .parentCode(parentCode)
                .level(dto.getLevel() != null ? dto.getLevel() : 1)
                .isHeader(dto.getIsHeader() != null ? dto.getIsHeader() : false)
                .isControlAccount(dto.getIsControlAccount() != null ? dto.getIsControlAccount() : false)
                .controlAccountType(dto.getControlAccountType())
                .normalBalance(dto.getNormalBalance())
                .openingBalance(dto.getOpeningBalance() != null ? dto.getOpeningBalance() : BigDecimal.ZERO)
                .currentBalance(dto.getCurrentBalance() != null ? dto.getCurrentBalance() : BigDecimal.ZERO)
                .description(dto.getDescription())
                .isActive(dto.getIsActive() != null ? dto.getIsActive() : true)
                .displayOrder(dto.getDisplayOrder())
                .ledgerType(dto.getLedgerType() != null && !dto.getLedgerType().trim().isEmpty()
                        ? dto.getLedgerType() : "General Ledger")
                .isSystem(dto.getIsSystem() != null ? dto.getIsSystem() : false)
                .build();
    }
}