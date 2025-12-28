package com.asg.hb.accounts_previous.service;

import com.asg.hb.accounts_previous.dto.AccountSubGroupDTO;
import com.asg.hb.accounts_previous.model.AccountSubGroups;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AccountSubGroupsService {
    List<AccountSubGroups> getAllAccountSubGroups();
    AccountSubGroups getAccountSubGroupsById(Long id);
    AccountSubGroups saveAccountSubGroups(AccountSubGroups accountSubGroups);
    void deleteAccountSubGroup(Long id);

    // DTO methods
    List<AccountSubGroupDTO> getAllAccountSubGroupsDTO();
    AccountSubGroupDTO getAccountSubGroupDTOById(Long id);
    AccountSubGroupDTO createAccountSubGroups(AccountSubGroupDTO accountSubGroupDTO);
    AccountSubGroupDTO updateAccountSubGroups(Long id, AccountSubGroupDTO accountSubGroupDTO);
    List<AccountSubGroupDTO> getAccountSubGroupsByLedgerTypeId(Long ledgerTypeId);
    List<AccountSubGroupDTO> getAccountSubGroupsByGroupId(Long groupId);
    AccountSubGroupDTO approveAccountSubGroups(Long id, Long approvedById);
    AccountSubGroupDTO rejectAccountSubGroups(Long id);

    // Pagination method
    Page<AccountSubGroupDTO> getAllAccountSubGroupsDTOPaginated(int page, int size);
}