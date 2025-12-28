package com.asg.hb.accounts_previous.service;

import com.asg.hb.accounts_previous.dto.AccountSubLedgerDTO;
import com.asg.hb.accounts_previous.model.*;
import com.asg.hb.common.util.ApprovalStatus;
import com.asg.hb.accounts.model.AccountStakeholders;
import com.asg.hb.accounts_previous.repository.*;
import com.asg.hb.admin.model.User;
import com.asg.hb.admin.repository.UserRepository;
import com.asg.hb.sales.model.SetupAreas;
import com.asg.hb.sales.model.SetupDivisions;
import com.asg.hb.sales.model.SetupMarkets;
import com.asg.hb.accounts.repository.AccountStakeholdersRepository;
import com.asg.hb.sales.repository.SetupAreasRepository;
import com.asg.hb.sales.repository.SetupDivisionsRepository;
import com.asg.hb.sales.repository.SetupMarketsRepository;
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
public class AccountSubLedgersServiceImpl implements AccountSubLedgersService {

    private final AccountSubLedgersRepository subLedgerRepository;
    private final AccountLedgerTypesRepository ledgerTypeRepository;
    private final AccountGlTypesRepository glTypeRepository;
    private final AccountGroupsRepository groupRepository;
    private final AccountSubGroupsRepository subGroupRepository;
    private final AccountLedgersRepository ledgerRepository;
    private final AccountStakeholdersRepository customerRepository;
    private final SetupDivisionsRepository divisionRepository;
    private final SetupAreasRepository areaRepository;
    private final SetupMarketsRepository marketRepository;
    private final UserRepository userRepository;

    @Override
    public List<AccountSubLedgers> getAllAccountSubLedgers() {
        return subLedgerRepository.findAll();
    }

    @Override
    public AccountSubLedgers getAccountSubLedgersById(Long id) {
        return subLedgerRepository.findById(id).orElse(null);
    }

    @Override
    public AccountSubLedgers saveAccountSubLedgers(AccountSubLedgers subLedger) {
        return subLedgerRepository.save(subLedger);
    }

    @Override
    public void deleteAccountSubLedgers(Long id) {
        subLedgerRepository.deleteById(id);
    }

    @Override
    public List<AccountSubLedgerDTO> getAllAccountSubLedgersDTO() {
        return subLedgerRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AccountSubLedgerDTO getAccountSubLedgersDTOById(Long id) {
        AccountSubLedgers subLedger = subLedgerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sub Ledger not found with id: " + id));
        return convertToDTO(subLedger);
    }

    @Override
    public AccountSubLedgerDTO createAccountSubLedgers(AccountSubLedgerDTO subLedgerDTO) {
        AccountSubLedgers subLedger = convertToEntity(subLedgerDTO);
        subLedger.setCode(generateNextCode());
        subLedger.setApprovedStatus(ApprovalStatus.PROGRESS);
        AccountSubLedgers savedSubLedger = subLedgerRepository.save(subLedger);
        return convertToDTO(savedSubLedger);
    }

    @Override
    public String generateNextCode() {
        List<AccountSubLedgers> allSubLedgers = subLedgerRepository.findAll(Sort.by(Sort.Direction.DESC, "code"));

        if (allSubLedgers.isEmpty()) {
            return "200000";
        }

        try {
            String lastCode = allSubLedgers.get(0).getCode();
            long nextNumber = Long.parseLong(lastCode) + 1;
            return String.format("%06d", nextNumber);
        } catch (NumberFormatException e) {
            return "200000";
        }
    }

    @Override
    public AccountSubLedgerDTO updateAccountSubLedgers(Long id, AccountSubLedgerDTO subLedgerDTO) {
        AccountSubLedgers existingSubLedger = subLedgerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sub Ledger not found with id: " + id));

        AccountLedgerTypes ledgerType = ledgerTypeRepository.findById(subLedgerDTO.getLedgerTypeId())
                .orElseThrow(() -> new RuntimeException("Ledger Type not found with id: " + subLedgerDTO.getLedgerTypeId()));

        AccountGroups group = groupRepository.findById(subLedgerDTO.getGroupId())
                .orElseThrow(() -> new RuntimeException("Group not found with id: " + subLedgerDTO.getGroupId()));

        AccountSubGroups subGroup = subGroupRepository.findById(subLedgerDTO.getSubGroupId())
                .orElseThrow(() -> new RuntimeException("Sub Group not found with id: " + subLedgerDTO.getSubGroupId()));

        AccountLedgers ledger = ledgerRepository.findById(subLedgerDTO.getLedgerId())
                .orElseThrow(() -> new RuntimeException("Ledger not found with id: " + subLedgerDTO.getLedgerId()));

        existingSubLedger.setCode(subLedgerDTO.getCode());
        existingSubLedger.setLedgerType(ledgerType);
        existingSubLedger.setGroup(group);
        existingSubLedger.setSubGroup(subGroup);
        existingSubLedger.setLedger(ledger);
        existingSubLedger.setName(subLedgerDTO.getName());
        existingSubLedger.setNameBangla(subLedgerDTO.getNameBangla());
        existingSubLedger.setStatus(subLedgerDTO.getStatus());

        // Handle optional relationships
        if (subLedgerDTO.getGlTypeId() != null) {
            AccountGlTypes glType = glTypeRepository.findById(subLedgerDTO.getGlTypeId())
                    .orElseThrow(() -> new RuntimeException("GL Type not found with id: " + subLedgerDTO.getGlTypeId()));
            existingSubLedger.setGlType(glType);
        } else {
            existingSubLedger.setGlType(null);
        }

        if (subLedgerDTO.getCustomerId() != null) {
            AccountStakeholders customer = customerRepository.findById(subLedgerDTO.getCustomerId())
                    .orElseThrow(() -> new RuntimeException("Customer not found with id: " + subLedgerDTO.getCustomerId()));
            existingSubLedger.setCustomer(customer);
        } else {
            existingSubLedger.setCustomer(null);
        }

        if (subLedgerDTO.getDivisionId() != null) {
            SetupDivisions division = divisionRepository.findById(subLedgerDTO.getDivisionId())
                    .orElseThrow(() -> new RuntimeException("Division not found with id: " + subLedgerDTO.getDivisionId()));
            existingSubLedger.setDivision(division);
        } else {
            existingSubLedger.setDivision(null);
        }

        if (subLedgerDTO.getAreaId() != null) {
            SetupAreas area = areaRepository.findById(subLedgerDTO.getAreaId())
                    .orElseThrow(() -> new RuntimeException("Area not found with id: " + subLedgerDTO.getAreaId()));
            existingSubLedger.setArea(area);
        } else {
            existingSubLedger.setArea(null);
        }

        if (subLedgerDTO.getMarketId() != null) {
            SetupMarkets market = marketRepository.findById(subLedgerDTO.getMarketId())
                    .orElseThrow(() -> new RuntimeException("Market not found with id: " + subLedgerDTO.getMarketId()));
            existingSubLedger.setMarket(market);
        } else {
            existingSubLedger.setMarket(null);
        }

        AccountSubLedgers updatedSubLedger = subLedgerRepository.save(existingSubLedger);
        return convertToDTO(updatedSubLedger);
    }

    @Override
    public List<AccountSubLedgerDTO> getAccountSubLedgersByLedgerTypeId(Long ledgerTypeId) {
        return subLedgerRepository.findByLedgerTypeId(ledgerTypeId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountSubLedgerDTO> getAccountSubLedgersByGlTypeId(Long glTypeId) {
        return subLedgerRepository.findByGlTypeId(glTypeId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountSubLedgerDTO> getAccountSubLedgersByGroupId(Long groupId) {
        return subLedgerRepository.findByGroupId(groupId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountSubLedgerDTO> getAccountSubLedgersBySubGroupId(Long subGroupId) {
        return subLedgerRepository.findBySubGroupId(subGroupId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountSubLedgerDTO> getAccountSubLedgersByLedgerId(Long ledgerId) {
        return subLedgerRepository.findByLedgerId(ledgerId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountSubLedgerDTO> getAccountSubLedgersByCustomerId(Long customerId) {
        return subLedgerRepository.findByCustomerId(customerId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountSubLedgerDTO> getAccountSubLedgersByDivisionId(Long divisionId) {
        return subLedgerRepository.findByDivisionId(divisionId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountSubLedgerDTO> getAccountSubLedgersByAreaId(Long areaId) {
        return subLedgerRepository.findByAreaId(areaId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountSubLedgerDTO> getAccountSubLedgersByMarketId(Long marketId) {
        return subLedgerRepository.findByMarketId(marketId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountSubLedgerDTO> getAccountSubLedgersByApprovedStatus(ApprovalStatus approvedStatus) {
        return subLedgerRepository.findByApprovedStatus(approvedStatus)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AccountSubLedgerDTO approveAccountSubLedgers(Long id, Long approvedById) {
        AccountSubLedgers subLedger = subLedgerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sub Ledger not found with id: " + id));

        User approvedBy = userRepository.findById(approvedById)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + approvedById));

        subLedger.setApprovedStatus(ApprovalStatus.APPROVED);
        subLedger.setApprovedDate(LocalDateTime.now());
        subLedger.setApprovedBy(approvedBy);

        AccountSubLedgers updatedSubLedger = subLedgerRepository.save(subLedger);
        return convertToDTO(updatedSubLedger);
    }

    @Override
    public AccountSubLedgerDTO rejectAccountSubLedgers(Long id) {
        AccountSubLedgers subLedger = subLedgerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sub Ledger not found with id: " + id));

        subLedger.setApprovedStatus(ApprovalStatus.REJECTED);
        subLedger.setApprovedDate(LocalDateTime.now());

        AccountSubLedgers updatedSubLedger = subLedgerRepository.save(subLedger);
        return convertToDTO(updatedSubLedger);
    }

    // Utility methods for conversion
    private AccountSubLedgerDTO convertToDTO(AccountSubLedgers subLedger) {
        if (subLedger == null) {
            return null;
        }
        return new AccountSubLedgerDTO(
                subLedger.getId(),
                subLedger.getCode(),
                subLedger.getLedgerType() != null ? subLedger.getLedgerType().getId() : null,
                subLedger.getLedgerType() != null ? subLedger.getLedgerType().getName() : null,
                subLedger.getGlType() != null ? subLedger.getGlType().getId() : null,
                subLedger.getGlType() != null ? subLedger.getGlType().getName() : null,
                subLedger.getGroup() != null ? subLedger.getGroup().getId() : null,
                subLedger.getGroup() != null ? subLedger.getGroup().getName() : null,
                subLedger.getSubGroup() != null ? subLedger.getSubGroup().getId() : null,
                subLedger.getSubGroup() != null ? subLedger.getSubGroup().getName() : null,
                subLedger.getLedger() != null ? subLedger.getLedger().getId() : null,
                subLedger.getLedger() != null ? subLedger.getLedger().getName() : null,
                subLedger.getName(),
                subLedger.getNameBangla(),
                subLedger.getCustomer() != null ? subLedger.getCustomer().getId() : null,
                subLedger.getCustomer() != null ? subLedger.getCustomer().getRefName() : null,
                subLedger.getDivision() != null ? subLedger.getDivision().getId() : null,
                subLedger.getDivision() != null ? subLedger.getDivision().getName() : null,
                subLedger.getArea() != null ? subLedger.getArea().getId() : null,
                subLedger.getArea() != null ? subLedger.getArea().getName() : null,
                subLedger.getMarket() != null ? subLedger.getMarket().getId() : null,
                subLedger.getMarket() != null ? subLedger.getMarket().getName() : null,
                subLedger.getApprovedStatus(),
                subLedger.getApprovedDate(),
                subLedger.getApprovedBy() != null ? subLedger.getApprovedBy().getId() : null,
                subLedger.getApprovedBy() != null ? subLedger.getApprovedBy().getUsername() : null,
                subLedger.getStatus(),
                subLedger.getType(),
                subLedger.getCatCode(),
                subLedger.getSubCatCode(),
                subLedger.getTotalTrnQty()
        );
    }

    private AccountSubLedgers convertToEntity(AccountSubLedgerDTO subLedgerDTO) {
        if (subLedgerDTO == null) {
            return null;
        }

        AccountLedgerTypes ledgerType = ledgerTypeRepository.findById(subLedgerDTO.getLedgerTypeId())
                .orElseThrow(() -> new RuntimeException("Ledger Type not found with id: " + subLedgerDTO.getLedgerTypeId()));

        AccountGroups group = groupRepository.findById(subLedgerDTO.getGroupId())
                .orElseThrow(() -> new RuntimeException("Group not found with id: " + subLedgerDTO.getGroupId()));

        AccountSubGroups subGroup = subGroupRepository.findById(subLedgerDTO.getSubGroupId())
                .orElseThrow(() -> new RuntimeException("Sub Group not found with id: " + subLedgerDTO.getSubGroupId()));

        AccountLedgers ledger = ledgerRepository.findById(subLedgerDTO.getLedgerId())
                .orElseThrow(() -> new RuntimeException("Ledger not found with id: " + subLedgerDTO.getLedgerId()));

        AccountSubLedgers subLedger = new AccountSubLedgers();
        subLedger.setId(subLedgerDTO.getId());
        subLedger.setCode(subLedgerDTO.getCode());
        subLedger.setLedgerType(ledgerType);
        subLedger.setGroup(group);
        subLedger.setSubGroup(subGroup);
        subLedger.setLedger(ledger);
        subLedger.setName(subLedgerDTO.getName());
        subLedger.setNameBangla(subLedgerDTO.getNameBangla());
        subLedger.setApprovedStatus(subLedgerDTO.getApprovedStatus() != null ? subLedgerDTO.getApprovedStatus() : ApprovalStatus.PROGRESS);
        subLedger.setApprovedDate(subLedgerDTO.getApprovedDate());

        // Handle optional relationships
        if (subLedgerDTO.getGlTypeId() != null) {
            subLedger.setGlType(glTypeRepository.findById(subLedgerDTO.getGlTypeId()).orElse(null));
        }

        if (subLedgerDTO.getCustomerId() != null) {
            subLedger.setCustomer(customerRepository.findById(subLedgerDTO.getCustomerId()).orElse(null));
        }

        if (subLedgerDTO.getDivisionId() != null) {
            subLedger.setDivision(divisionRepository.findById(subLedgerDTO.getDivisionId()).orElse(null));
        }

        if (subLedgerDTO.getAreaId() != null) {
            subLedger.setArea(areaRepository.findById(subLedgerDTO.getAreaId()).orElse(null));
        }

        if (subLedgerDTO.getMarketId() != null) {
            subLedger.setMarket(marketRepository.findById(subLedgerDTO.getMarketId()).orElse(null));
        }

        if (subLedgerDTO.getApprovedById() != null) {
            subLedger.setApprovedBy(userRepository.findById(subLedgerDTO.getApprovedById()).orElse(null));
        }

        subLedger.setStatus(subLedgerDTO.getStatus() != null ? subLedgerDTO.getStatus() : true);
        return subLedger;
    }

    @Override
    public Page<AccountSubLedgerDTO> getAllAccountSubLedgersDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<AccountSubLedgers> subLedgerPage = subLedgerRepository.findAll(pageable);
        return subLedgerPage.map(this::convertToDTO);
    }
}