package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountPeriodDTO;
import com.asg.hb.accounts.model.AccountPeriod;
import com.asg.hb.common.enums.PeriodStatus;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AccountPeriodService {

    List<AccountPeriod> getAllAccountPeriods();

    AccountPeriod getAccountPeriodById(Long id);

    AccountPeriod saveAccountPeriod(AccountPeriod accountPeriod);

    void deleteAccountPeriod(Long id);

    // DTO methods
    List<AccountPeriodDTO> getAllAccountPeriodsDTO();

    AccountPeriodDTO getAccountPeriodDTOById(Long id);

    AccountPeriodDTO createAccountPeriod(AccountPeriodDTO accountPeriodDTO);

    AccountPeriodDTO updateAccountPeriod(Long id, AccountPeriodDTO accountPeriodDTO);

    // Pagination method
    Page<AccountPeriodDTO> getAllAccountPeriodsDTOPaginated(int page, int size);

    // Additional query methods
    List<AccountPeriodDTO> getByFiscalYear(Integer fiscalYear);

    List<AccountPeriodDTO> getByStatus(PeriodStatus status);

    List<AccountPeriodDTO> getByFiscalYearAndStatus(Integer fiscalYear, PeriodStatus status);

    List<Integer> getDistinctFiscalYears();

    // Period status management
    AccountPeriodDTO closePeriod(Long id, Long userId);

    AccountPeriodDTO lockPeriod(Long id);

    AccountPeriodDTO reopenPeriod(Long id);

    // Bulk operations
    void generatePeriodsForFiscalYear(Integer fiscalYear);

    List<AccountPeriodDTO> getAllOpenPeriods();
}