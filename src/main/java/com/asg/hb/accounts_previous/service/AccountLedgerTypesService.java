package com.asg.hb.accounts_previous.service;

import com.asg.hb.accounts_previous.dto.AccountLedgerTypeDTO;
import com.asg.hb.accounts_previous.model.AccountLedgerTypes;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AccountLedgerTypesService {
    List<AccountLedgerTypes> getAllAccountLedgerTypes();
    AccountLedgerTypes getAccountLedgerTypesById(Long id);
    AccountLedgerTypes saveAccountLedgerTypes(AccountLedgerTypes ledgerType);
    void deleteAccountLedgerTypes(Long id);

    // DTO methods
    List<AccountLedgerTypeDTO> getAllAccountLedgerTypesDTO();
    AccountLedgerTypeDTO getAccountLedgerTypesDTOById(Long id);
    AccountLedgerTypeDTO createAccountLedgerTypes(AccountLedgerTypeDTO ledgerTypeDTO);
    AccountLedgerTypeDTO updateAccountLedgerTypes(Long id, AccountLedgerTypeDTO ledgerTypeDTO);

    // Pagination method
    Page<AccountLedgerTypeDTO> getAllAccountLedgerTypesDTOPaginated(int page, int size);
}