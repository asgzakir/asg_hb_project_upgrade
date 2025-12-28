package com.asg.hb.accounts_previous.service;

import com.asg.hb.accounts_previous.dto.AccountGroupDTO;
import com.asg.hb.accounts_previous.model.AccountGroups;
import com.asg.hb.common.util.ApprovalStatus;
import com.asg.hb.accounts_previous.model.AccountLedgerTypes;
import com.asg.hb.accounts_previous.repository.AccountGroupsRepository;
import com.asg.hb.accounts_previous.repository.AccountLedgerTypesRepository;
import com.asg.hb.admin.model.User;
import com.asg.hb.admin.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountGroupsServiceImpl implements AccountGroupsService {

    private final AccountGroupsRepository accountGroupsRepository;
    private final AccountLedgerTypesRepository ledgerTypeRepository;
    private final UserRepository userRepository;

    @Override
    public List<AccountGroups> getAllAccountGroups() {
        return accountGroupsRepository.findAll();
    }

    @Override
    public AccountGroups getAccountGroupsById(Long id) {
        return accountGroupsRepository.findById(id).orElse(null);
    }

    @Override
    public AccountGroups saveAccountGroups(AccountGroups accountGroups) {
        return accountGroupsRepository.save(accountGroups);
    }

    @Override
    public void deleteAccountGroups(Long id) {
        accountGroupsRepository.deleteById(id);
    }

    @Override
    public List<AccountGroupDTO> getAllAccountGroupsDTO() {
        return accountGroupsRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AccountGroupDTO> getAllAccountGroupsDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<AccountGroups> accountGroupPage = accountGroupsRepository.findAll(pageable);
        return accountGroupPage.map(this::convertToDTO);
    }

    @Override
    public AccountGroupDTO getAccountGroupsDTOById(Long id) {
        AccountGroups accountGroups = accountGroupsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Group not found with id: " + id));
        return convertToDTO(accountGroups);
    }

    @Override
    public AccountGroupDTO createAccountGroups(AccountGroupDTO accountGroupDTO) {
        AccountGroups accountGroups = convertToEntity(accountGroupDTO);
        accountGroups.setApprovedStatus(ApprovalStatus.PROGRESS);
        AccountGroups savedAccountGroups = accountGroupsRepository.save(accountGroups);
        return convertToDTO(savedAccountGroups);
    }

    @Override
    public AccountGroupDTO updateAccountGroups(Long id, AccountGroupDTO accountGroupDTO) {
        AccountGroups existingAccountGroups = accountGroupsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Group not found with id: " + id));

        AccountLedgerTypes ledgerType = ledgerTypeRepository.findById(accountGroupDTO.getLedgerTypeId())
                .orElseThrow(() -> new RuntimeException("Ledger Type not found with id: " + accountGroupDTO.getLedgerTypeId()));

        existingAccountGroups.setCode(accountGroupDTO.getCode());
        existingAccountGroups.setLedgerType(ledgerType);
        existingAccountGroups.setName(accountGroupDTO.getName());
        existingAccountGroups.setNameBangla(accountGroupDTO.getNameBangla());
        existingAccountGroups.setStatus(accountGroupDTO.getStatus());

        AccountGroups updatedAccountGroups = accountGroupsRepository.save(existingAccountGroups);
        return convertToDTO(updatedAccountGroups);
    }

    @Override
    public List<AccountGroupDTO> getAccountGroupsByLedgerTypeId(Long ledgerTypeId) {
        return accountGroupsRepository.findByLedgerTypeId(ledgerTypeId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AccountGroupDTO approveAccountGroups(Long id, Long approvedById) {
        AccountGroups accountGroups = accountGroupsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Group not found with id: " + id));

        User approvedBy = userRepository.findById(approvedById)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + approvedById));

        accountGroups.setApprovedStatus(ApprovalStatus.APPROVED);
        accountGroups.setApprovedDate(LocalDateTime.now());
        accountGroups.setApprovedBy(approvedBy);

        AccountGroups updatedAccountGroups = accountGroupsRepository.save(accountGroups);
        return convertToDTO(updatedAccountGroups);
    }

    @Override
    public AccountGroupDTO rejectAccountGroups(Long id) {
        AccountGroups accountGroups = accountGroupsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Group not found with id: " + id));

        accountGroups.setApprovedStatus(ApprovalStatus.REJECTED);
        accountGroups.setApprovedDate(LocalDateTime.now());

        AccountGroups updatedAccountGroups = accountGroupsRepository.save(accountGroups);
        return convertToDTO(updatedAccountGroups);
    }

    // Utility methods for conversion
    private AccountGroupDTO convertToDTO(AccountGroups accountGroups) {
        if (accountGroups == null) {
            return null;
        }
        return new AccountGroupDTO(
                accountGroups.getId(),
                accountGroups.getCode(),
                accountGroups.getLedgerType() != null ? accountGroups.getLedgerType().getId() : null,
                accountGroups.getLedgerType() != null ? accountGroups.getLedgerType().getName() : null,
                accountGroups.getName(),
                accountGroups.getNameBangla(),
                accountGroups.getApprovedStatus(),
                accountGroups.getApprovedDate(),
                accountGroups.getApprovedBy() != null ? accountGroups.getApprovedBy().getId() : null,
                accountGroups.getApprovedBy() != null ? accountGroups.getApprovedBy().getUsername() : null,
                accountGroups.getStatus()
        );
    }

    private AccountGroups convertToEntity(AccountGroupDTO accountGroupDTO) {
        if (accountGroupDTO == null) {
            return null;
        }

        AccountLedgerTypes ledgerType = ledgerTypeRepository.findById(accountGroupDTO.getLedgerTypeId())
                .orElseThrow(() -> new RuntimeException("Ledger Type not found with id: " + accountGroupDTO.getLedgerTypeId()));

        AccountGroups accountGroups = new AccountGroups();
        accountGroups.setId(accountGroupDTO.getId());
        accountGroups.setCode(accountGroupDTO.getCode());
        accountGroups.setLedgerType(ledgerType);
        accountGroups.setName(accountGroupDTO.getName());
        accountGroups.setNameBangla(accountGroupDTO.getNameBangla());
        accountGroups.setStatus(accountGroupDTO.getStatus() != null ? accountGroupDTO.getStatus() : true);
        return accountGroups;
    }
}