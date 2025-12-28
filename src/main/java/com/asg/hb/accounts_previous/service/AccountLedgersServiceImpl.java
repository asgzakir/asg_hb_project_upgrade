package com.asg.hb.accounts_previous.service;

import com.asg.hb.accounts_previous.dto.AccountLedgerDTO;
import com.asg.hb.accounts_previous.model.AccountGroups;
import com.asg.hb.accounts_previous.model.AccountLedgerTypes;
import com.asg.hb.accounts_previous.model.AccountSubGroups;
import com.asg.hb.accounts_previous.model.AccountLedgers;
import com.asg.hb.common.util.ApprovalStatus;
import com.asg.hb.accounts_previous.repository.AccountGroupsRepository;
import com.asg.hb.accounts_previous.repository.AccountLedgersRepository;
import com.asg.hb.accounts_previous.repository.AccountLedgerTypesRepository;
import com.asg.hb.accounts_previous.repository.AccountSubGroupsRepository;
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
public class AccountLedgersServiceImpl implements AccountLedgersService {

    private final AccountLedgersRepository ledgerRepository;
    private final AccountLedgerTypesRepository ledgerTypeRepository;
    private final AccountGroupsRepository groupRepository;
    private final AccountSubGroupsRepository subGroupRepository;
    private final UserRepository userRepository;

    @Override
    public List<AccountLedgers> getAllAccountLedgers() {
        return ledgerRepository.findAll();
    }

    @Override
    public AccountLedgers getAccountLedgersById(Long id) {
        return ledgerRepository.findById(id).orElse(null);
    }

    @Override
    public AccountLedgers saveAccountLedgers(AccountLedgers ledger) {
        return ledgerRepository.save(ledger);
    }

    @Override
    public void deleteAccountLedgers(Long id) {
        ledgerRepository.deleteById(id);
    }

    @Override
    public List<AccountLedgerDTO> getAllAccountLedgersDTO() {
        return ledgerRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AccountLedgerDTO> getAllAccountLedgersDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<AccountLedgers> ledgerPage = ledgerRepository.findAll(pageable);
        return ledgerPage.map(this::convertToDTO);
    }

    @Override
    public AccountLedgerDTO getAccountLedgersDTOById(Long id) {
        AccountLedgers ledger = ledgerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger not found with id: " + id));
        return convertToDTO(ledger);
    }

    @Override
    public AccountLedgerDTO createAccountLedgers(AccountLedgerDTO ledgerDTO) {
        AccountLedgers ledger = convertToEntity(ledgerDTO);
        ledger.setCode(generateNextCode());
        ledger.setApprovedStatus(ApprovalStatus.PROGRESS);
        AccountLedgers savedLedger = ledgerRepository.save(ledger);
        return convertToDTO(savedLedger);
    }

    @Override
    public String generateNextCode() {
        List<AccountLedgers> allLedgers = ledgerRepository.findAll(Sort.by(Sort.Direction.DESC, "code"));

        if (allLedgers.isEmpty()) {
            return "100000";
        }

        try {
            String lastCode = allLedgers.get(0).getCode();
            long nextNumber = Long.parseLong(lastCode) + 1;
            return String.format("%06d", nextNumber);
        } catch (NumberFormatException e) {
            return "100000";
        }
    }

    @Override
    public AccountLedgerDTO updateAccountLedgers(Long id, AccountLedgerDTO ledgerDTO) {
        AccountLedgers existingLedger = ledgerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger not found with id: " + id));

        AccountLedgerTypes ledgerType = ledgerTypeRepository.findById(ledgerDTO.getLedgerTypeId())
                .orElseThrow(() -> new RuntimeException("Ledger Type not found with id: " + ledgerDTO.getLedgerTypeId()));

        AccountGroups group = groupRepository.findById(ledgerDTO.getGroupId())
                .orElseThrow(() -> new RuntimeException("Group not found with id: " + ledgerDTO.getGroupId()));

        AccountSubGroups subGroup = subGroupRepository.findById(ledgerDTO.getSubGroupId())
                .orElseThrow(() -> new RuntimeException("Sub Group not found with id: " + ledgerDTO.getSubGroupId()));

        existingLedger.setCode(ledgerDTO.getCode());
        existingLedger.setLedgerType(ledgerType);
        existingLedger.setGroup(group);
        existingLedger.setSubGroup(subGroup);
        existingLedger.setName(ledgerDTO.getName());
        existingLedger.setNameBangla(ledgerDTO.getNameBangla());
        existingLedger.setStatus(ledgerDTO.getStatus());

        AccountLedgers updatedLedger = ledgerRepository.save(existingLedger);
        return convertToDTO(updatedLedger);
    }

    @Override
    public List<AccountLedgerDTO> getAccountLedgersByLedgerTypeId(Long ledgerTypeId) {
        return ledgerRepository.findByLedgerTypeId(ledgerTypeId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountLedgerDTO> getAccountLedgersByGroupId(Long groupId) {
        return ledgerRepository.findByGroupId(groupId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountLedgerDTO> getAccountLedgersBySubGroupId(Long subGroupId) {
        return ledgerRepository.findBySubGroupId(subGroupId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountLedgerDTO> getAccountLedgersByApprovedStatus(ApprovalStatus approvedStatus) {
        return ledgerRepository.findByApprovedStatus(approvedStatus)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AccountLedgerDTO approveAccountLedgers(Long id, Long approvedById) {
        AccountLedgers ledger = ledgerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger not found with id: " + id));

        User approvedBy = userRepository.findById(approvedById)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + approvedById));

        ledger.setApprovedStatus(ApprovalStatus.APPROVED);
        ledger.setApprovedDate(LocalDateTime.now());
        ledger.setApprovedBy(approvedBy);

        AccountLedgers updatedLedger = ledgerRepository.save(ledger);
        return convertToDTO(updatedLedger);
    }

    @Override
    public AccountLedgerDTO rejectAccountLedgers(Long id) {
        AccountLedgers ledger = ledgerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger not found with id: " + id));

        ledger.setApprovedStatus(ApprovalStatus.REJECTED);
        ledger.setApprovedDate(LocalDateTime.now());

        AccountLedgers updatedLedger = ledgerRepository.save(ledger);
        return convertToDTO(updatedLedger);
    }

    // Utility methods for conversion
    private AccountLedgerDTO convertToDTO(AccountLedgers ledger) {
        if (ledger == null) {
            return null;
        }
        return new AccountLedgerDTO(
                ledger.getId(),
                ledger.getCode(),
                ledger.getLedgerType() != null ? ledger.getLedgerType().getId() : null,
                ledger.getLedgerType() != null ? ledger.getLedgerType().getName() : null,
                ledger.getGroup() != null ? ledger.getGroup().getId() : null,
                ledger.getGroup() != null ? ledger.getGroup().getName() : null,
                ledger.getSubGroup() != null ? ledger.getSubGroup().getId() : null,
                ledger.getSubGroup() != null ? ledger.getSubGroup().getName() : null,
                ledger.getName(),
                ledger.getNameBangla(),
                ledger.getApprovedStatus(),
                ledger.getApprovedDate(),
                ledger.getApprovedBy() != null ? ledger.getApprovedBy().getId() : null,
                ledger.getApprovedBy() != null ? ledger.getApprovedBy().getUsername() : null,
                ledger.getStatus()
        );
    }

    private AccountLedgers convertToEntity(AccountLedgerDTO ledgerDTO) {
        if (ledgerDTO == null) {
            return null;
        }

        AccountLedgerTypes ledgerType = ledgerTypeRepository.findById(ledgerDTO.getLedgerTypeId())
                .orElseThrow(() -> new RuntimeException("Ledger Type not found with id: " + ledgerDTO.getLedgerTypeId()));

        AccountGroups group = groupRepository.findById(ledgerDTO.getGroupId())
                .orElseThrow(() -> new RuntimeException("Group not found with id: " + ledgerDTO.getGroupId()));

        AccountSubGroups subGroup = subGroupRepository.findById(ledgerDTO.getSubGroupId())
                .orElseThrow(() -> new RuntimeException("Sub Group not found with id: " + ledgerDTO.getSubGroupId()));

        AccountLedgers ledger = new AccountLedgers();
        ledger.setId(ledgerDTO.getId());
        ledger.setCode(ledgerDTO.getCode());
        ledger.setLedgerType(ledgerType);
        ledger.setGroup(group);
        ledger.setSubGroup(subGroup);
        ledger.setName(ledgerDTO.getName());
        ledger.setNameBangla(ledgerDTO.getNameBangla());
        ledger.setApprovedStatus(ledgerDTO.getApprovedStatus() != null ? ledgerDTO.getApprovedStatus() : ApprovalStatus.PROGRESS);
        ledger.setApprovedDate(ledgerDTO.getApprovedDate());

        if (ledgerDTO.getApprovedById() != null) {
            ledger.setApprovedBy(userRepository.findById(ledgerDTO.getApprovedById())
                    .orElse(null));
        }

        ledger.setStatus(ledgerDTO.getStatus() != null ? ledgerDTO.getStatus() : true);
        return ledger;
    }
}