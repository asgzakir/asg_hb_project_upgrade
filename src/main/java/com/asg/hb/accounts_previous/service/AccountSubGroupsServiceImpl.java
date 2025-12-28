package com.asg.hb.accounts_previous.service;

import com.asg.hb.accounts_previous.dto.AccountSubGroupDTO;
import com.asg.hb.accounts_previous.model.AccountGroups;
import com.asg.hb.accounts_previous.model.AccountSubGroups;
import com.asg.hb.accounts_previous.model.AccountLedgerTypes;
import com.asg.hb.common.util.ApprovalStatus;
import com.asg.hb.accounts_previous.repository.AccountSubGroupsRepository;
import com.asg.hb.accounts_previous.repository.AccountLedgerTypesRepository;
import com.asg.hb.accounts_previous.repository.AccountGroupsRepository;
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
public class AccountSubGroupsServiceImpl implements AccountSubGroupsService {

    private final AccountSubGroupsRepository accountSubGroupsRepository;
    private final AccountLedgerTypesRepository ledgerTypeRepository;
    private final AccountGroupsRepository accountGroupsRepository;
    private final UserRepository userRepository;

    @Override
    public List<AccountSubGroups> getAllAccountSubGroups() {
        return accountSubGroupsRepository.findAll();
    }

    @Override
    public AccountSubGroups getAccountSubGroupsById(Long id) {
        return accountSubGroupsRepository.findById(id).orElse(null);
    }

    @Override
    public AccountSubGroups saveAccountSubGroups(AccountSubGroups accountSubGroups) {
        return accountSubGroupsRepository.save(accountSubGroups);
    }

    @Override
    public void deleteAccountSubGroup(Long id) {
        accountSubGroupsRepository.deleteById(id);
    }

    @Override
    public List<AccountSubGroupDTO> getAllAccountSubGroupsDTO() {
        return accountSubGroupsRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AccountSubGroupDTO> getAllAccountSubGroupsDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<AccountSubGroups> accountSubGroupPage = accountSubGroupsRepository.findAll(pageable);
        return accountSubGroupPage.map(this::convertToDTO);
    }

    @Override
    public AccountSubGroupDTO getAccountSubGroupDTOById(Long id) {
        AccountSubGroups accountSubGroups = accountSubGroupsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Sub Group not found with id: " + id));
        return convertToDTO(accountSubGroups);
    }

    @Override
    public AccountSubGroupDTO createAccountSubGroups(AccountSubGroupDTO accountSubGroupDTO) {
        AccountSubGroups accountSubGroups = convertToEntity(accountSubGroupDTO);
        accountSubGroups.setApprovedStatus(ApprovalStatus.PROGRESS);
        AccountSubGroups savedAccountSubGroups = accountSubGroupsRepository.save(accountSubGroups);
        return convertToDTO(savedAccountSubGroups);
    }

    @Override
    public AccountSubGroupDTO updateAccountSubGroups(Long id, AccountSubGroupDTO accountSubGroupDTO) {
        AccountSubGroups existingAccountSubGroups = accountSubGroupsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Sub Group not found with id: " + id));

        AccountLedgerTypes ledgerType = ledgerTypeRepository.findById(accountSubGroupDTO.getLedgerTypeId())
                .orElseThrow(() -> new RuntimeException("Ledger Type not found with id: " + accountSubGroupDTO.getLedgerTypeId()));

        AccountGroups group = accountGroupsRepository.findById(accountSubGroupDTO.getGroupId())
                .orElseThrow(() -> new RuntimeException("Group not found with id: " + accountSubGroupDTO.getGroupId()));

        existingAccountSubGroups.setCode(accountSubGroupDTO.getCode());
        existingAccountSubGroups.setLedgerType(ledgerType);
        existingAccountSubGroups.setGroup(group);
        existingAccountSubGroups.setName(accountSubGroupDTO.getName());
        existingAccountSubGroups.setNameBangla(accountSubGroupDTO.getNameBangla());
        existingAccountSubGroups.setStatus(accountSubGroupDTO.getStatus());

        AccountSubGroups updatedAccountSubGroups = accountSubGroupsRepository.save(existingAccountSubGroups);
        return convertToDTO(updatedAccountSubGroups);
    }

    @Override
    public List<AccountSubGroupDTO> getAccountSubGroupsByLedgerTypeId(Long ledgerTypeId) {
        return accountSubGroupsRepository.findByLedgerTypeId(ledgerTypeId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountSubGroupDTO> getAccountSubGroupsByGroupId(Long groupId) {
        return accountSubGroupsRepository.findByGroupId(groupId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AccountSubGroupDTO approveAccountSubGroups(Long id, Long approvedById) {
        AccountSubGroups accountSubGroups = accountSubGroupsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Sub Group not found with id: " + id));

        User approvedBy = userRepository.findById(approvedById)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + approvedById));

        accountSubGroups.setApprovedStatus(ApprovalStatus.APPROVED);
        accountSubGroups.setApprovedDate(LocalDateTime.now());
        accountSubGroups.setApprovedBy(approvedBy);

        AccountSubGroups updatedAccountSubGroups = accountSubGroupsRepository.save(accountSubGroups);
        return convertToDTO(updatedAccountSubGroups);
    }

    @Override
    public AccountSubGroupDTO rejectAccountSubGroups(Long id) {
        AccountSubGroups accountSubGroups = accountSubGroupsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account Sub Group not found with id: " + id));

        accountSubGroups.setApprovedStatus(ApprovalStatus.REJECTED);
        accountSubGroups.setApprovedDate(LocalDateTime.now());

        AccountSubGroups updatedAccountSubGroups = accountSubGroupsRepository.save(accountSubGroups);
        return convertToDTO(updatedAccountSubGroups);
    }

    // Utility methods for conversion
    private AccountSubGroupDTO convertToDTO(AccountSubGroups accountSubGroups) {
        if (accountSubGroups == null) {
            return null;
        }
        return new AccountSubGroupDTO(
                accountSubGroups.getId(),
                accountSubGroups.getCode(),
                accountSubGroups.getLedgerType() != null ? accountSubGroups.getLedgerType().getId() : null,
                accountSubGroups.getLedgerType() != null ? accountSubGroups.getLedgerType().getName() : null,
                accountSubGroups.getGroup() != null ? accountSubGroups.getGroup().getId() : null,
                accountSubGroups.getGroup() != null ? accountSubGroups.getGroup().getName() : null,
                accountSubGroups.getName(),
                accountSubGroups.getNameBangla(),
                accountSubGroups.getApprovedStatus(),
                accountSubGroups.getApprovedDate(),
                accountSubGroups.getApprovedBy() != null ? accountSubGroups.getApprovedBy().getId() : null,
                accountSubGroups.getApprovedBy() != null ? accountSubGroups.getApprovedBy().getUsername() : null,
                accountSubGroups.getStatus()
        );
    }

    private AccountSubGroups convertToEntity(AccountSubGroupDTO accountSubGroupDTO) {
        if (accountSubGroupDTO == null) {
            return null;
        }

        AccountLedgerTypes ledgerType = ledgerTypeRepository.findById(accountSubGroupDTO.getLedgerTypeId())
                .orElseThrow(() -> new RuntimeException("Ledger Type not found with id: " + accountSubGroupDTO.getLedgerTypeId()));

        AccountGroups group = accountGroupsRepository.findById(accountSubGroupDTO.getGroupId())
                .orElseThrow(() -> new RuntimeException("Group not found with id: " + accountSubGroupDTO.getGroupId()));

        AccountSubGroups accountSubGroups = new AccountSubGroups();
        accountSubGroups.setId(accountSubGroupDTO.getId());
        accountSubGroups.setCode(accountSubGroupDTO.getCode());
        accountSubGroups.setLedgerType(ledgerType);
        accountSubGroups.setGroup(group);
        accountSubGroups.setName(accountSubGroupDTO.getName());
        accountSubGroups.setNameBangla(accountSubGroupDTO.getNameBangla());
        accountSubGroups.setStatus(accountSubGroupDTO.getStatus() != null ? accountSubGroupDTO.getStatus() : true);
        return accountSubGroups;
    }
}