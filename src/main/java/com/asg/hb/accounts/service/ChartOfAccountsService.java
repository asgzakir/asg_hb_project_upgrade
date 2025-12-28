package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountHierarchyDTO;
import com.asg.hb.accounts.dto.ChartOfAccountsDTO;
import com.asg.hb.accounts.model.ChartOfAccounts;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ChartOfAccountsService {

    // Basic CRUD operations
    List<ChartOfAccounts> getAllAccounts();
    ChartOfAccounts getAccountById(Long id);
    ChartOfAccounts getAccountByCode(String accountCode);
    ChartOfAccounts saveAccount(ChartOfAccounts account);
    void deleteAccount(Long id);

    // DTO methods
    List<ChartOfAccountsDTO> getAllChartOfAccountsDTO();
    ChartOfAccountsDTO getAccountDTOById(Long id);
    ChartOfAccountsDTO getAccountDTOByCode(String accountCode);
    ChartOfAccountsDTO createAccount(ChartOfAccountsDTO accountDTO);
    ChartOfAccountsDTO updateAccount(Long id, ChartOfAccountsDTO accountDTO);

    // Tree structure methods
    List<ChartOfAccountsDTO> getAccountTreeStructure();
    List<ChartOfAccountsDTO> getRootAccounts();
    List<ChartOfAccountsDTO> getChildAccounts(String parentCode);
    ChartOfAccountsDTO buildAccountTreeNode(ChartOfAccounts account);

    // Pagination method
    Page<ChartOfAccountsDTO> getAllAccountsDTOPaginated(int page, int size);

    // Utility methods
    boolean hasChildren(String accountCode);
    List<ChartOfAccountsDTO> getLeafAccounts();
    String generateAccountCode(String parentCode);

    void toggleMenuStatus(Long id);

    // NEW: Methods for journal entry cascading dropdowns
    List<ChartOfAccountsDTO> getAccountsByLevelAndParent(Integer level, Integer parentId);
    AccountHierarchyDTO getAccountHierarchy(Long accountId);
    List<ChartOfAccountsDTO> getAccountsByLevel(Integer level);
}
