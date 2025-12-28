package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountPeriodDTO;
import com.asg.hb.accounts.model.AccountPeriod;
import com.asg.hb.accounts.repository.AccountPeriodRepository;
import com.asg.hb.common.enums.PeriodNumber;
import com.asg.hb.common.enums.PeriodStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountPeriodServiceImpl implements AccountPeriodService {

    private final AccountPeriodRepository accountPeriodRepository;

    @Override
    public List<AccountPeriod> getAllAccountPeriods() {
        return accountPeriodRepository.findAll();
    }

    @Override
    public AccountPeriod getAccountPeriodById(Long id) {
        return accountPeriodRepository.findById(id).orElse(null);
    }

    @Override
    public AccountPeriod saveAccountPeriod(AccountPeriod accountPeriod) {
        return accountPeriodRepository.save(accountPeriod);
    }

    @Override
    public void deleteAccountPeriod(Long id) {
        AccountPeriod period = accountPeriodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Period not found with id: " + id));

        // Check if period is locked
        if (period.isLocked()) {
            throw new IllegalStateException("Cannot delete a locked period");
        }

        // Check if period is closed
        if (period.isClosed()) {
            throw new IllegalStateException("Cannot delete a closed period. Please reopen it first.");
        }

        accountPeriodRepository.deleteById(id);
    }

    @Override
    public List<AccountPeriodDTO> getAllAccountPeriodsDTO() {
        return accountPeriodRepository.findAll(Sort.by(Sort.Direction.DESC, "fiscalYear").and(Sort.by(Sort.Direction.ASC, "periodNumber")))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AccountPeriodDTO> getAllAccountPeriodsDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "fiscalYear").and(Sort.by(Sort.Direction.ASC, "periodNumber")));
        Page<AccountPeriod> accountPeriodPage = accountPeriodRepository.findAll(pageable);
        return accountPeriodPage.map(this::convertToDTO);
    }

    @Override
    public AccountPeriodDTO getAccountPeriodDTOById(Long id) {
        AccountPeriod accountPeriod = accountPeriodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Period not found with id: " + id));
        return convertToDTO(accountPeriod);
    }

    @Override
    @Transactional
    public AccountPeriodDTO createAccountPeriod(AccountPeriodDTO accountPeriodDTO) {
        // Check for duplicate entry
        boolean exists = accountPeriodRepository.existsByFiscalYearAndPeriodNumber(
                accountPeriodDTO.getFiscalYear(),
                accountPeriodDTO.getPeriodNumber(),
                null
        );

        if (exists) {
            throw new IllegalArgumentException("Period already exists for this fiscal year and period number");
        }

        AccountPeriod accountPeriod = convertToEntity(accountPeriodDTO);

        // Auto-set dates and period name
        accountPeriod.setMonthDates();

        AccountPeriod savedAccountPeriod = accountPeriodRepository.save(accountPeriod);
        return convertToDTO(savedAccountPeriod);
    }

    @Override
    @Transactional
    public AccountPeriodDTO updateAccountPeriod(Long id, AccountPeriodDTO accountPeriodDTO) {
        AccountPeriod existingAccountPeriod = accountPeriodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Period not found with id: " + id));

        // Check if period is locked
        if (existingAccountPeriod.isLocked()) {
            throw new IllegalStateException("Cannot update a locked period");
        }

        // Check for duplicate entry (excluding current record)
        boolean exists = accountPeriodRepository.existsByFiscalYearAndPeriodNumber(
                accountPeriodDTO.getFiscalYear(),
                accountPeriodDTO.getPeriodNumber(),
                id
        );

        if (exists) {
            throw new IllegalArgumentException("Period already exists for this fiscal year and period number");
        }

        existingAccountPeriod.setFiscalYear(accountPeriodDTO.getFiscalYear());
        existingAccountPeriod.setPeriodNumber(accountPeriodDTO.getPeriodNumber());
        existingAccountPeriod.setStartDate(accountPeriodDTO.getStartDate());
        existingAccountPeriod.setEndDate(accountPeriodDTO.getEndDate());
        existingAccountPeriod.setStatus(accountPeriodDTO.getStatus());
        existingAccountPeriod.setNotes(accountPeriodDTO.getNotes());

        // Auto-set period name
        existingAccountPeriod.setPeriodName(accountPeriodDTO.getPeriodNumber().getName());

        AccountPeriod updatedAccountPeriod = accountPeriodRepository.save(existingAccountPeriod);
        return convertToDTO(updatedAccountPeriod);
    }

    @Override
    public List<AccountPeriodDTO> getByFiscalYear(Integer fiscalYear) {
        return accountPeriodRepository.findByFiscalYear(fiscalYear)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountPeriodDTO> getByStatus(PeriodStatus status) {
        return accountPeriodRepository.findByStatus(status)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountPeriodDTO> getByFiscalYearAndStatus(Integer fiscalYear, PeriodStatus status) {
        return accountPeriodRepository.findByFiscalYearAndStatus(fiscalYear, status)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<Integer> getDistinctFiscalYears() {
        return accountPeriodRepository.findDistinctFiscalYears();
    }

    @Override
    @Transactional
    public AccountPeriodDTO closePeriod(Long id, Long userId) {
        AccountPeriod period = accountPeriodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Period not found with id: " + id));

        if (period.isClosed() || period.isLocked()) {
            throw new IllegalStateException("Period is already closed or locked");
        }

        period.close(userId);
        AccountPeriod savedPeriod = accountPeriodRepository.save(period);
        return convertToDTO(savedPeriod);
    }

    @Override
    @Transactional
    public AccountPeriodDTO lockPeriod(Long id) {
        AccountPeriod period = accountPeriodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Period not found with id: " + id));

        if (!period.isClosed()) {
            throw new IllegalStateException("Only closed periods can be locked. Please close the period first.");
        }

        if (period.isLocked()) {
            throw new IllegalStateException("Period is already locked");
        }

        period.lock();
        AccountPeriod savedPeriod = accountPeriodRepository.save(period);
        return convertToDTO(savedPeriod);
    }

    @Override
    @Transactional
    public AccountPeriodDTO reopenPeriod(Long id) {
        AccountPeriod period = accountPeriodRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Period not found with id: " + id));

        period.reopen(); // This will throw exception if period is locked
        AccountPeriod savedPeriod = accountPeriodRepository.save(period);
        return convertToDTO(savedPeriod);
    }

    @Override
    @Transactional
    public void generatePeriodsForFiscalYear(Integer fiscalYear) {
        // Check if periods already exist for this fiscal year
        long existingCount = accountPeriodRepository.countByFiscalYear(fiscalYear);
        if (existingCount > 0) {
            throw new IllegalArgumentException("Periods already exist for fiscal year " + fiscalYear);
        }

        // Generate 12 periods (one for each month)
        for (PeriodNumber periodNumber : PeriodNumber.values()) {
            AccountPeriod period = new AccountPeriod();
            period.setFiscalYear(fiscalYear);
            period.setPeriodNumber(periodNumber);
            period.setStatus(PeriodStatus.CLOSED);
            period.setMonthDates(); // Auto-calculate dates and set period name

            accountPeriodRepository.save(period);
        }
    }

    @Override
    public List<AccountPeriodDTO> getAllOpenPeriods() {
        return accountPeriodRepository.findAllOpenPeriods()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Utility methods for conversion
    private AccountPeriodDTO convertToDTO(AccountPeriod accountPeriod) {
        if (accountPeriod == null) {
            return null;
        }

        AccountPeriodDTO dto = new AccountPeriodDTO();
        dto.setId(accountPeriod.getId());
        dto.setFiscalYear(accountPeriod.getFiscalYear());
        dto.setPeriodNumber(accountPeriod.getPeriodNumber());
        dto.setPeriodName(accountPeriod.getPeriodName());
        dto.setStartDate(accountPeriod.getStartDate());
        dto.setEndDate(accountPeriod.getEndDate());
        dto.setStatus(accountPeriod.getStatus());
        dto.setClosedBy(accountPeriod.getClosedBy());
        dto.setClosedAt(accountPeriod.getClosedAt());
        dto.setNotes(accountPeriod.getNotes());

        // You can add user name lookup here if needed
        // if (accountPeriod.getClosedBy() != null) {
        //     User user = userRepository.findById(accountPeriod.getClosedBy()).orElse(null);
        //     if (user != null) {
        //         dto.setClosedByName(user.getUsername());
        //     }
        // }

        return dto;
    }

    private AccountPeriod convertToEntity(AccountPeriodDTO accountPeriodDTO) {
        if (accountPeriodDTO == null) {
            return null;
        }

        AccountPeriod accountPeriod = new AccountPeriod();
        accountPeriod.setId(accountPeriodDTO.getId());
        accountPeriod.setFiscalYear(accountPeriodDTO.getFiscalYear());
        accountPeriod.setPeriodNumber(accountPeriodDTO.getPeriodNumber());
        accountPeriod.setPeriodName(accountPeriodDTO.getPeriodName());
        accountPeriod.setStartDate(accountPeriodDTO.getStartDate());
        accountPeriod.setEndDate(accountPeriodDTO.getEndDate());
        accountPeriod.setStatus(accountPeriodDTO.getStatus() != null ? accountPeriodDTO.getStatus() : PeriodStatus.OPEN);
        accountPeriod.setClosedBy(accountPeriodDTO.getClosedBy());
        accountPeriod.setClosedAt(accountPeriodDTO.getClosedAt());
        accountPeriod.setNotes(accountPeriodDTO.getNotes());

        return accountPeriod;
    }
}