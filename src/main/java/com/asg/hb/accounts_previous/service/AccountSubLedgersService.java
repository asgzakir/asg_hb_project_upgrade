package com.asg.hb.accounts_previous.service;

import com.asg.hb.accounts_previous.dto.AccountSubLedgerDTO;
import com.asg.hb.accounts_previous.model.AccountSubLedgers;
import com.asg.hb.common.util.ApprovalStatus;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AccountSubLedgersService {
    List<AccountSubLedgers> getAllAccountSubLedgers();
    AccountSubLedgers getAccountSubLedgersById(Long id);
    AccountSubLedgers saveAccountSubLedgers(AccountSubLedgers subLedger);
    void deleteAccountSubLedgers(Long id);

    // DTO methods
    List<AccountSubLedgerDTO> getAllAccountSubLedgersDTO();
    AccountSubLedgerDTO getAccountSubLedgersDTOById(Long id);
    AccountSubLedgerDTO createAccountSubLedgers(AccountSubLedgerDTO subLedgerDTO);
    AccountSubLedgerDTO updateAccountSubLedgers(Long id, AccountSubLedgerDTO subLedgerDTO);
    String generateNextCode();

    // Pagination method
    Page<AccountSubLedgerDTO> getAllAccountSubLedgersDTOPaginated(int page, int size);

    // Filter methods
    List<AccountSubLedgerDTO> getAccountSubLedgersByLedgerTypeId(Long ledgerTypeId);
    List<AccountSubLedgerDTO> getAccountSubLedgersByGlTypeId(Long glTypeId);
    List<AccountSubLedgerDTO> getAccountSubLedgersByGroupId(Long groupId);
    List<AccountSubLedgerDTO> getAccountSubLedgersBySubGroupId(Long subGroupId);
    List<AccountSubLedgerDTO> getAccountSubLedgersByLedgerId(Long ledgerId);
    List<AccountSubLedgerDTO> getAccountSubLedgersByCustomerId(Long customerId);
    List<AccountSubLedgerDTO> getAccountSubLedgersByDivisionId(Long divisionId);
    List<AccountSubLedgerDTO> getAccountSubLedgersByAreaId(Long areaId);
    List<AccountSubLedgerDTO> getAccountSubLedgersByMarketId(Long marketId);
    List<AccountSubLedgerDTO> getAccountSubLedgersByApprovedStatus(ApprovalStatus approvedStatus);

    // Approval methods
    AccountSubLedgerDTO approveAccountSubLedgers(Long id, Long approvedById);
    AccountSubLedgerDTO rejectAccountSubLedgers(Long id);
}