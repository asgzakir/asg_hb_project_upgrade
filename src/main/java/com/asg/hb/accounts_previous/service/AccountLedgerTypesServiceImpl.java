package com.asg.hb.accounts_previous.service;

import com.asg.hb.accounts_previous.dto.AccountLedgerTypeDTO;
import com.asg.hb.accounts_previous.model.AccountLedgerTypes;
import com.asg.hb.accounts_previous.repository.AccountLedgerTypesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountLedgerTypesServiceImpl implements AccountLedgerTypesService {

    private final AccountLedgerTypesRepository ledgerTypeRepository;

    @Override
    public List<AccountLedgerTypes> getAllAccountLedgerTypes() {
        return ledgerTypeRepository.findAll();
    }

    @Override
    public AccountLedgerTypes getAccountLedgerTypesById(Long id) {
        return ledgerTypeRepository.findById(id).orElse(null);
    }

    @Override
    public AccountLedgerTypes saveAccountLedgerTypes(AccountLedgerTypes ledgerType) {
        return ledgerTypeRepository.save(ledgerType);
    }

    @Override
    public void deleteAccountLedgerTypes(Long id) {
        ledgerTypeRepository.deleteById(id);
    }

    @Override
    public List<AccountLedgerTypeDTO> getAllAccountLedgerTypesDTO() {
        return ledgerTypeRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AccountLedgerTypeDTO> getAllAccountLedgerTypesDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<AccountLedgerTypes> ledgerTypePage = ledgerTypeRepository.findAll(pageable);
        return ledgerTypePage.map(this::convertToDTO);
    }

    @Override
    public AccountLedgerTypeDTO getAccountLedgerTypesDTOById(Long id) {
        AccountLedgerTypes ledgerType = ledgerTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger Type not found with id: " + id));
        return convertToDTO(ledgerType);
    }

    @Override
    public AccountLedgerTypeDTO createAccountLedgerTypes(AccountLedgerTypeDTO ledgerTypeDTO) {
        AccountLedgerTypes ledgerType = convertToEntity(ledgerTypeDTO);
        AccountLedgerTypes savedLedgerType = ledgerTypeRepository.save(ledgerType);
        return convertToDTO(savedLedgerType);
    }

    @Override
    public AccountLedgerTypeDTO updateAccountLedgerTypes(Long id, AccountLedgerTypeDTO ledgerTypeDTO) {
        AccountLedgerTypes existingLedgerType = ledgerTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ledger Type not found with id: " + id));

        existingLedgerType.setCode(ledgerTypeDTO.getCode());
        existingLedgerType.setName(ledgerTypeDTO.getName());
        existingLedgerType.setNameBangla(ledgerTypeDTO.getNameBangla());
        existingLedgerType.setStatus(ledgerTypeDTO.getStatus());

        AccountLedgerTypes updatedLedgerType = ledgerTypeRepository.save(existingLedgerType);
        return convertToDTO(updatedLedgerType);
    }

    // Utility methods for conversion
    private AccountLedgerTypeDTO convertToDTO(AccountLedgerTypes ledgerType) {
        if (ledgerType == null) {
            return null;
        }
        return new AccountLedgerTypeDTO(
                ledgerType.getId(),
                ledgerType.getCode(),
                ledgerType.getName(),
                ledgerType.getNameBangla(),
                ledgerType.getStatus()
        );
    }

    private AccountLedgerTypes convertToEntity(AccountLedgerTypeDTO ledgerTypeDTO) {
        if (ledgerTypeDTO == null) {
            return null;
        }

        AccountLedgerTypes ledgerType = new AccountLedgerTypes();
        ledgerType.setId(ledgerTypeDTO.getId());
        ledgerType.setCode(ledgerTypeDTO.getCode());
        ledgerType.setName(ledgerTypeDTO.getName());
        ledgerType.setNameBangla(ledgerTypeDTO.getNameBangla());
        ledgerType.setStatus(ledgerTypeDTO.getStatus() != null ? ledgerTypeDTO.getStatus() : true);
        return ledgerType;
    }
}