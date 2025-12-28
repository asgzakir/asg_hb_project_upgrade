package com.asg.hb.accounts_previous.service;

import com.asg.hb.accounts_previous.dto.AccountLedgerDTO;
import com.asg.hb.accounts_previous.model.AccountLedgers;
import com.asg.hb.common.util.ApprovalStatus;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AccountLedgersService {
    List<AccountLedgers> getAllAccountLedgers();
    AccountLedgers getAccountLedgersById(Long id);
    AccountLedgers saveAccountLedgers(AccountLedgers ledger);
    void deleteAccountLedgers(Long id);

    // DTO methods
    List<AccountLedgerDTO> getAllAccountLedgersDTO();
    AccountLedgerDTO getAccountLedgersDTOById(Long id);
    AccountLedgerDTO createAccountLedgers(AccountLedgerDTO ledgerDTO);
    AccountLedgerDTO updateAccountLedgers(Long id, AccountLedgerDTO ledgerDTO);
    String generateNextCode();
    List<AccountLedgerDTO> getAccountLedgersByLedgerTypeId(Long ledgerTypeId);
    List<AccountLedgerDTO> getAccountLedgersByGroupId(Long groupId);
    List<AccountLedgerDTO> getAccountLedgersBySubGroupId(Long subGroupId);
    List<AccountLedgerDTO> getAccountLedgersByApprovedStatus(ApprovalStatus approvedStatus);

    // Approval methods
    AccountLedgerDTO approveAccountLedgers(Long id, Long approvedById);
    AccountLedgerDTO rejectAccountLedgers(Long id);

    // Pagination method
    Page<AccountLedgerDTO> getAllAccountLedgersDTOPaginated(int page, int size);
}