package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountPolicyDTO;
import com.asg.hb.accounts.model.AccountPolicy;
import com.asg.hb.accounts.model.AccountPolicyChartOfAccounts;
import com.asg.hb.accounts.model.ChartOfAccounts;
import com.asg.hb.accounts.repository.AccountPolicyRepository;
import com.asg.hb.accounts.repository.ChartOfAccountsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountPolicyServiceImpl implements AccountPolicyService {

    private final AccountPolicyRepository accountPolicyRepository;
    private final ChartOfAccountsRepository chartOfAccountsRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public List<AccountPolicy> getAllAccountPolicies() {
        log.debug("Fetching all account policies");
        return accountPolicyRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public AccountPolicy getAccountPolicyById(Long id) {
        log.debug("Fetching account policy with id: {}", id);
        return accountPolicyRepository.findById(id).orElse(null);
    }

    @Override
    public AccountPolicy saveAccountPolicy(AccountPolicy accountPolicy) {
        return accountPolicyRepository.save(accountPolicy);
    }

    @Override
    public void deleteAccountPolicy(Long id) {
        log.debug("Deleting account policy with id: {}", id);
        accountPolicyRepository.deleteById(id);
    }

    @Override
    public List<AccountPolicyDTO> getAllAccountPolicyDTO() {
        return accountPolicyRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AccountPolicyDTO> getAllAccountPolicyDTOPaginated(int page, int size) {
        log.debug("Fetching account policy DTOs - page: {}, size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<AccountPolicy> accountPolicyPage = accountPolicyRepository.findAll(pageable);
        return accountPolicyPage.map(this::convertToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isVoucherTypeExists(String voucherType) {
        return accountPolicyRepository.existsByVoucherType(voucherType);
    }

    @Override
    public AccountPolicyDTO getAccountPolicyDTOById(Long id) {
        log.debug("Fetching account policy DTO with id: {}", id);
        AccountPolicy accountPolicy = accountPolicyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Policy not found with id: " + id));
        return convertToDTO(accountPolicy);
    }

    @Override
    @Transactional
    public AccountPolicyDTO createAccountPolicy(AccountPolicyDTO accountPolicyDTO) {
        log.info("Creating new account policy with voucher type: {}", accountPolicyDTO.getVoucherType());

        AccountPolicy accountPolicy = new AccountPolicy();

        // Generate unique code if not provided
        accountPolicy.setCode(generateNextCode());
        accountPolicy.setVoucherType(accountPolicyDTO.getVoucherType());
        accountPolicy.setRemarks(accountPolicyDTO.getRemarks());

        // Save first to get the ID
        AccountPolicy savedAccountPolicy = accountPolicyRepository.save(accountPolicy);

        // Flush to ensure ID is generated
        entityManager.flush();

        // Add Chart of Accounts with voucher_type from AccountPolicy
        if (accountPolicyDTO.getChartOfAccountsIds() != null && !accountPolicyDTO.getChartOfAccountsIds().isEmpty()) {
            for (Long coaId : accountPolicyDTO.getChartOfAccountsIds()) {
                ChartOfAccounts chartOfAccounts = chartOfAccountsRepository.findById(coaId)
                        .orElseThrow(() -> new RuntimeException("Chart of Accounts not found with id: " + coaId));

                AccountPolicyChartOfAccounts apCoa = new AccountPolicyChartOfAccounts();
                AccountPolicyChartOfAccounts.AccountPolicyChartOfAccountsId id =
                        new AccountPolicyChartOfAccounts.AccountPolicyChartOfAccountsId();
                id.setAccountPolicyId(savedAccountPolicy.getId());
                id.setChartOfAccountsId(chartOfAccounts.getId());

                apCoa.setId(id);
                apCoa.setAccountPolicy(savedAccountPolicy);
                apCoa.setChartOfAccounts(chartOfAccounts);
                apCoa.setVoucherType(accountPolicyDTO.getVoucherType());

                savedAccountPolicy.getAccountPolicyChartOfAccounts().add(apCoa);
            }

            // Save again to persist the relationships
            savedAccountPolicy = accountPolicyRepository.save(savedAccountPolicy);
        }

        log.info("Account policy created successfully with code: {}", savedAccountPolicy.getCode());
        return convertToDTO(savedAccountPolicy);
    }

    @Override
    @Transactional
    public AccountPolicyDTO updateAccountPolicy(Long id, AccountPolicyDTO accountPolicyDTO) {
        log.info("Updating account policy with id: {}", id);

        AccountPolicy existingAccountPolicy = accountPolicyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Policy not found with id: " + id));

        // Update basic fields
        existingAccountPolicy.setVoucherType(accountPolicyDTO.getVoucherType());
        existingAccountPolicy.setRemarks(accountPolicyDTO.getRemarks());

        // Get the existing list
        List<AccountPolicyChartOfAccounts> existingList = existingAccountPolicy.getAccountPolicyChartOfAccounts();

        // Create a new list to hold the updated relationships
        List<AccountPolicyChartOfAccounts> newList = new ArrayList<>();

        // Add new Chart of Accounts relationships
        if (accountPolicyDTO.getChartOfAccountsIds() != null && !accountPolicyDTO.getChartOfAccountsIds().isEmpty()) {
            for (Long coaId : accountPolicyDTO.getChartOfAccountsIds()) {
                ChartOfAccounts chartOfAccounts = chartOfAccountsRepository.findById(coaId)
                        .orElseThrow(() -> new RuntimeException("Chart of Accounts not found with id: " + coaId));

                AccountPolicyChartOfAccounts apCoa = new AccountPolicyChartOfAccounts();
                AccountPolicyChartOfAccounts.AccountPolicyChartOfAccountsId apCoaId =
                        new AccountPolicyChartOfAccounts.AccountPolicyChartOfAccountsId();
                apCoaId.setAccountPolicyId(existingAccountPolicy.getId());
                apCoaId.setChartOfAccountsId(chartOfAccounts.getId());

                apCoa.setId(apCoaId);
                apCoa.setAccountPolicy(existingAccountPolicy);
                apCoa.setChartOfAccounts(chartOfAccounts);
                apCoa.setVoucherType(accountPolicyDTO.getVoucherType());

                newList.add(apCoa);
            }
        }

        // Clear the existing list (this will trigger orphan removal)
        existingList.clear();

        // Flush to ensure deletions are processed
        entityManager.flush();

        // Add all new relationships
        existingList.addAll(newList);

        // Save the updated entity
        AccountPolicy updatedAccountPolicy = accountPolicyRepository.save(existingAccountPolicy);

        // Flush to ensure all changes are persisted
        entityManager.flush();

        log.info("Account policy updated successfully with code: {}", updatedAccountPolicy.getCode());
        return convertToDTO(updatedAccountPolicy);
    }

    /**
     * Generate next unique code
     */
    private String generateNextCode() {
        Long maxCode = findMaxNumericCode();
        long nextCode = (maxCode == 0) ? 1001L : maxCode + 1;
        return String.valueOf(nextCode);
    }

    public Long findMaxNumericCode() {
        List<String> codes = accountPolicyRepository.findAllCodes();

        return codes.stream()
                .filter(code -> code.matches("^[0-9]+$"))
                .map(Long::parseLong)
                .max(Long::compareTo)
                .orElse(0L);
    }

    /**
     * Convert Entity to DTO
     */
    private AccountPolicyDTO convertToDTO(AccountPolicy accountPolicy) {
        if (accountPolicy == null) {
            return null;
        }

        AccountPolicyDTO dto = new AccountPolicyDTO();
        dto.setId(accountPolicy.getId());
        dto.setCode(accountPolicy.getCode());
        dto.setVoucherType(accountPolicy.getVoucherType());
        dto.setRemarks(accountPolicy.getRemarks());

        // Convert Chart of Accounts - collect IDs and names
        if (accountPolicy.getAccountPolicyChartOfAccounts() != null
                && !accountPolicy.getAccountPolicyChartOfAccounts().isEmpty()) {

            List<Long> ids = accountPolicy.getAccountPolicyChartOfAccounts().stream()
                    .map(apCoa -> apCoa.getChartOfAccounts().getId())
                    .collect(Collectors.toList());
            dto.setChartOfAccountsIds(ids);

            String names = accountPolicy.getAccountPolicyChartOfAccounts().stream()
                    .map(apCoa -> apCoa.getChartOfAccounts().getAccountCode()
                            + " - " + apCoa.getChartOfAccounts().getAccountName())
                    .collect(Collectors.joining(", "));
            dto.setChartOfAccountsNames(names);
        }

        return dto;
    }
}