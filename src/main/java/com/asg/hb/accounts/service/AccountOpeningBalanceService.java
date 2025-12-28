package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountOpeningBalanceDTO;
import com.asg.hb.accounts.model.AccountOpeningBalance;
import com.asg.hb.common.enums.PartyType;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AccountOpeningBalanceService {

    List<AccountOpeningBalance> getAllAccountOpeningBalances();

    AccountOpeningBalance getAccountOpeningBalanceById(Long id);

    AccountOpeningBalance saveAccountOpeningBalance(AccountOpeningBalance accountOpeningBalance);

    void deleteAccountOpeningBalance(Long id);

    // DTO methods
    List<AccountOpeningBalanceDTO> getAllAccountOpeningBalancesDTO();

    AccountOpeningBalanceDTO getAccountOpeningBalanceDTOById(Long id);

    AccountOpeningBalanceDTO createAccountOpeningBalance(AccountOpeningBalanceDTO accountOpeningBalanceDTO);

    AccountOpeningBalanceDTO updateAccountOpeningBalance(Long id, AccountOpeningBalanceDTO accountOpeningBalanceDTO);

    // Pagination method
    Page<AccountOpeningBalanceDTO> getAllAccountOpeningBalancesDTOPaginated(int page, int size);

    // Additional query methods
    List<AccountOpeningBalanceDTO> getByFiscalYear(Integer fiscalYear);

    List<AccountOpeningBalanceDTO> getByFiscalYearAndPartyType(Integer fiscalYear, PartyType partyType);

    List<Integer> getDistinctFiscalYears();
}