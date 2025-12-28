package com.asg.hb.accounts_previous.service;

import com.asg.hb.accounts_previous.dto.AccountGroupDTO;
import com.asg.hb.accounts_previous.model.AccountGroups;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AccountGroupsService {
    List<AccountGroups> getAllAccountGroups();
    AccountGroups getAccountGroupsById(Long id);
    AccountGroups saveAccountGroups(AccountGroups accountGroups);
    void deleteAccountGroups(Long id);

    // DTO methods
    List<AccountGroupDTO> getAllAccountGroupsDTO();
    AccountGroupDTO getAccountGroupsDTOById(Long id);
    AccountGroupDTO createAccountGroups(AccountGroupDTO accountGroupDTO);
    AccountGroupDTO updateAccountGroups(Long id, AccountGroupDTO accountGroupDTO);
    List<AccountGroupDTO> getAccountGroupsByLedgerTypeId(Long ledgerTypeId);
    AccountGroupDTO approveAccountGroups(Long id, Long approvedById);
    AccountGroupDTO rejectAccountGroups(Long id);

    // Pagination method
    Page<AccountGroupDTO> getAllAccountGroupsDTOPaginated(int page, int size);
}