package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountOpeningBalanceDTO;
import com.asg.hb.accounts.model.AccountOpeningBalance;
import com.asg.hb.accounts.model.AccountCostCenter;
import com.asg.hb.accounts.model.AccountStakeholders;
import com.asg.hb.accounts.model.ChartOfAccounts;
import com.asg.hb.accounts.repository.AccountOpeningBalanceRepository;
import com.asg.hb.accounts.repository.AccountCostCenterRepository;
import com.asg.hb.accounts.repository.AccountStakeholdersRepository;
import com.asg.hb.accounts.repository.ChartOfAccountsRepository;
import com.asg.hb.common.enums.PartyType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountOpeningBalanceServiceImpl implements AccountOpeningBalanceService {

    private final AccountOpeningBalanceRepository accountOpeningBalanceRepository;
    private final ChartOfAccountsRepository chartOfAccountsRepository;
    private final AccountStakeholdersRepository accountStakeholdersRepository;
    private final AccountCostCenterRepository accountCostCenterRepository;

    @Override
    public List<AccountOpeningBalance> getAllAccountOpeningBalances() {
        return accountOpeningBalanceRepository.findAll();
    }

    @Override
    public AccountOpeningBalance getAccountOpeningBalanceById(Long id) {
        return accountOpeningBalanceRepository.findById(id).orElse(null);
    }

    @Override
    public AccountOpeningBalance saveAccountOpeningBalance(AccountOpeningBalance accountOpeningBalance) {
        return accountOpeningBalanceRepository.save(accountOpeningBalance);
    }

    @Override
    public void deleteAccountOpeningBalance(Long id) {
        AccountOpeningBalance openingBalance = accountOpeningBalanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Opening Balance not found with id: " + id));

        // Before deleting, update the chart of accounts opening balance back to zero
        ChartOfAccounts chartOfAccounts = openingBalance.getChartOfAccounts();
        if (chartOfAccounts != null) {
            chartOfAccounts.setOpeningBalance(BigDecimal.ZERO);
            chartOfAccountsRepository.save(chartOfAccounts);
        }

        accountOpeningBalanceRepository.deleteById(id);
    }

    @Override
    public List<AccountOpeningBalanceDTO> getAllAccountOpeningBalancesDTO() {
        return accountOpeningBalanceRepository.findAll(Sort.by(Sort.Direction.DESC, "fiscalYear", "id"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AccountOpeningBalanceDTO> getAllAccountOpeningBalancesDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "fiscalYear").and(Sort.by(Sort.Direction.ASC, "id")));
        Page<AccountOpeningBalance> accountOpeningBalancePage = accountOpeningBalanceRepository.findAll(pageable);
        return accountOpeningBalancePage.map(this::convertToDTO);
    }

    @Override
    public AccountOpeningBalanceDTO getAccountOpeningBalanceDTOById(Long id) {
        AccountOpeningBalance accountOpeningBalance = accountOpeningBalanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Opening Balance not found with id: " + id));
        return convertToDTO(accountOpeningBalance);
    }

    @Override
    @Transactional
    public AccountOpeningBalanceDTO createAccountOpeningBalance(AccountOpeningBalanceDTO accountOpeningBalanceDTO) {
        // Check for duplicate entry
        boolean exists = accountOpeningBalanceRepository.existsByUniqueConstraint(
                accountOpeningBalanceDTO.getFiscalYear(),
                accountOpeningBalanceDTO.getChartOfAccountsId(),
                accountOpeningBalanceDTO.getStakeholdersId(),
                accountOpeningBalanceDTO.getCostCenterId(),
                null
        );

        if (exists) {
            throw new IllegalArgumentException("Opening balance already exists for this combination of Fiscal Year, Account, Stakeholder, and Cost Center");
        }

        AccountOpeningBalance accountOpeningBalance = convertToEntity(accountOpeningBalanceDTO);
        AccountOpeningBalance savedAccountOpeningBalance = accountOpeningBalanceRepository.save(accountOpeningBalance);

        // Update Chart of Accounts opening balance
        updateChartOfAccountsOpeningBalance(savedAccountOpeningBalance);

        return convertToDTO(savedAccountOpeningBalance);
    }

    @Override
    @Transactional
    public AccountOpeningBalanceDTO updateAccountOpeningBalance(Long id, AccountOpeningBalanceDTO accountOpeningBalanceDTO) {
        AccountOpeningBalance existingAccountOpeningBalance = accountOpeningBalanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Opening Balance not found with id: " + id));

        // Check for duplicate entry (excluding current record)
        boolean exists = accountOpeningBalanceRepository.existsByUniqueConstraint(
                accountOpeningBalanceDTO.getFiscalYear(),
                accountOpeningBalanceDTO.getChartOfAccountsId(),
                accountOpeningBalanceDTO.getStakeholdersId(),
                accountOpeningBalanceDTO.getCostCenterId(),
                id
        );

        if (exists) {
            throw new IllegalArgumentException("Opening balance already exists for this combination of Fiscal Year, Account, Stakeholder, and Cost Center");
        }

        ChartOfAccounts chartOfAccounts = chartOfAccountsRepository.findById(accountOpeningBalanceDTO.getChartOfAccountsId())
                .orElseThrow(() -> new RuntimeException("Chart of Accounts not found with id: " + accountOpeningBalanceDTO.getChartOfAccountsId()));

        AccountStakeholders stakeholders = null;
        if (accountOpeningBalanceDTO.getStakeholdersId() != null) {
            stakeholders = accountStakeholdersRepository.findById(accountOpeningBalanceDTO.getStakeholdersId())
                    .orElseThrow(() -> new RuntimeException("Stakeholder not found with id: " + accountOpeningBalanceDTO.getStakeholdersId()));
        }

        AccountCostCenter costCenter = null;
        if (accountOpeningBalanceDTO.getCostCenterId() != null) {
            costCenter = accountCostCenterRepository.findById(accountOpeningBalanceDTO.getCostCenterId())
                    .orElseThrow(() -> new RuntimeException("Cost Center not found with id: " + accountOpeningBalanceDTO.getCostCenterId()));
        }

        existingAccountOpeningBalance.setFiscalYear(accountOpeningBalanceDTO.getFiscalYear());
        existingAccountOpeningBalance.setChartOfAccounts(chartOfAccounts);
        existingAccountOpeningBalance.setStakeholders(stakeholders);
        existingAccountOpeningBalance.setPartyType(accountOpeningBalanceDTO.getPartyType());
        existingAccountOpeningBalance.setCostCenter(costCenter);
        existingAccountOpeningBalance.setOpeningDebit(accountOpeningBalanceDTO.getOpeningDebit());
        existingAccountOpeningBalance.setOpeningCredit(accountOpeningBalanceDTO.getOpeningCredit());
        existingAccountOpeningBalance.setNotes(accountOpeningBalanceDTO.getNotes());
        existingAccountOpeningBalance.setNetBalance(accountOpeningBalanceDTO.getNetBalance());

        AccountOpeningBalance updatedAccountOpeningBalance = accountOpeningBalanceRepository.save(existingAccountOpeningBalance);

        // Update Chart of Accounts opening balance
        updateChartOfAccountsOpeningBalance(updatedAccountOpeningBalance);

        return convertToDTO(updatedAccountOpeningBalance);
    }

    @Override
    public List<AccountOpeningBalanceDTO> getByFiscalYear(Integer fiscalYear) {
        return accountOpeningBalanceRepository.findByFiscalYear(fiscalYear)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountOpeningBalanceDTO> getByFiscalYearAndPartyType(Integer fiscalYear, PartyType partyType) {
        return accountOpeningBalanceRepository.findByFiscalYearAndPartyType(fiscalYear, partyType)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<Integer> getDistinctFiscalYears() {
        return accountOpeningBalanceRepository.findDistinctFiscalYears();
    }

    /**
     * Update Chart of Accounts opening balance based on account opening balance
     * Net balance = Opening Debit - Opening Credit
     */
    private void updateChartOfAccountsOpeningBalance(AccountOpeningBalance accountOpeningBalance) {
        ChartOfAccounts chartOfAccounts = accountOpeningBalance.getChartOfAccounts();
        if (chartOfAccounts != null) {
            BigDecimal netBalance = accountOpeningBalance.getNetBalance();
            chartOfAccounts.setOpeningBalance(netBalance != null ? netBalance : BigDecimal.ZERO);
            chartOfAccountsRepository.save(chartOfAccounts);
        }
    }

    // Utility methods for conversion
    private AccountOpeningBalanceDTO convertToDTO(AccountOpeningBalance accountOpeningBalance) {
        if (accountOpeningBalance == null) {
            return null;
        }

        AccountOpeningBalanceDTO dto = new AccountOpeningBalanceDTO();
        dto.setId(accountOpeningBalance.getId());
        dto.setFiscalYear(accountOpeningBalance.getFiscalYear());

        if (accountOpeningBalance.getChartOfAccounts() != null) {
            dto.setChartOfAccountsId(accountOpeningBalance.getChartOfAccounts().getId());
            dto.setChartOfAccountsName(accountOpeningBalance.getChartOfAccounts().getAccountName());
            dto.setChartOfAccountsCode(accountOpeningBalance.getChartOfAccounts().getAccountCode());
        }

        if (accountOpeningBalance.getStakeholders() != null) {
            dto.setStakeholdersId(accountOpeningBalance.getStakeholders().getId());
            dto.setStakeholdersName(accountOpeningBalance.getStakeholders().getBusinessName());
        }

        dto.setPartyType(accountOpeningBalance.getPartyType());

        if (accountOpeningBalance.getCostCenter() != null) {
            dto.setCostCenterId(accountOpeningBalance.getCostCenter().getId());
            dto.setCostCenterName(accountOpeningBalance.getCostCenter().getName());
        }

        dto.setOpeningDebit(accountOpeningBalance.getOpeningDebit());
        dto.setOpeningCredit(accountOpeningBalance.getOpeningCredit());
        dto.setNetBalance(accountOpeningBalance.getNetBalance());
        dto.setNotes(accountOpeningBalance.getNotes());

        return dto;
    }

    private AccountOpeningBalance convertToEntity(AccountOpeningBalanceDTO accountOpeningBalanceDTO) {
        if (accountOpeningBalanceDTO == null) {
            return null;
        }

        ChartOfAccounts chartOfAccounts = chartOfAccountsRepository.findById(accountOpeningBalanceDTO.getChartOfAccountsId())
                .orElseThrow(() -> new RuntimeException("Chart of Accounts not found with id: " + accountOpeningBalanceDTO.getChartOfAccountsId()));

        AccountStakeholders stakeholders = null;
        if (accountOpeningBalanceDTO.getStakeholdersId() != null) {
            stakeholders = accountStakeholdersRepository.findById(accountOpeningBalanceDTO.getStakeholdersId())
                    .orElseThrow(() -> new RuntimeException("Stakeholder not found with id: " + accountOpeningBalanceDTO.getStakeholdersId()));
        }

        AccountCostCenter costCenter = null;
        if (accountOpeningBalanceDTO.getCostCenterId() != null) {
            costCenter = accountCostCenterRepository.findById(accountOpeningBalanceDTO.getCostCenterId())
                    .orElseThrow(() -> new RuntimeException("Cost Center not found with id: " + accountOpeningBalanceDTO.getCostCenterId()));
        }

        AccountOpeningBalance accountOpeningBalance = new AccountOpeningBalance();
        accountOpeningBalance.setId(accountOpeningBalanceDTO.getId());
        accountOpeningBalance.setFiscalYear(accountOpeningBalanceDTO.getFiscalYear());
        accountOpeningBalance.setChartOfAccounts(chartOfAccounts);
        accountOpeningBalance.setStakeholders(stakeholders);
        accountOpeningBalance.setPartyType(accountOpeningBalanceDTO.getPartyType());
        accountOpeningBalance.setCostCenter(costCenter);
        accountOpeningBalance.setOpeningDebit(accountOpeningBalanceDTO.getOpeningDebit() != null ?
                accountOpeningBalanceDTO.getOpeningDebit() : BigDecimal.ZERO);
        accountOpeningBalance.setOpeningCredit(accountOpeningBalanceDTO.getOpeningCredit() != null ?
                accountOpeningBalanceDTO.getOpeningCredit() : BigDecimal.ZERO);
        accountOpeningBalance.setNotes(accountOpeningBalanceDTO.getNotes());
        accountOpeningBalance.setNetBalance(accountOpeningBalanceDTO.getNetBalance());

        return accountOpeningBalance;
    }
}