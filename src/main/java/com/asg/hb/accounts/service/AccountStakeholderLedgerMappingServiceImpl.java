package com.asg.hb.accounts.service.impl;

import com.asg.hb.accounts.dto.AccountStakeholderLedgerMappingDTO;
import com.asg.hb.accounts.model.AccountStakeholderLedgerMapping;
import com.asg.hb.accounts.model.AccountStakeholders;
import com.asg.hb.accounts.model.ChartOfAccounts;
import com.asg.hb.accounts.repository.AccountStakeholderLedgerMappingRepository;
import com.asg.hb.accounts.repository.AccountStakeholdersRepository;
import com.asg.hb.accounts.repository.ChartOfAccountsRepository;
import com.asg.hb.accounts.service.AccountStakeholderLedgerMappingService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountStakeholderLedgerMappingServiceImpl implements AccountStakeholderLedgerMappingService {

    private final AccountStakeholderLedgerMappingRepository repository;
    private final AccountStakeholdersRepository stakeholdersRepository;
    private final ChartOfAccountsRepository chartOfAccountsRepository;

    @Autowired
    public AccountStakeholderLedgerMappingServiceImpl(
            AccountStakeholderLedgerMappingRepository repository,
            AccountStakeholdersRepository stakeholdersRepository,
            ChartOfAccountsRepository chartOfAccountsRepository) {
        this.repository = repository;
        this.stakeholdersRepository = stakeholdersRepository;
        this.chartOfAccountsRepository = chartOfAccountsRepository;
    }

    @Override
    public List<AccountStakeholderLedgerMappingDTO> getMappingsByStakeholderId(Long stakeholderId) {
        return repository.findByStakeholderId(stakeholderId)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void saveMappings(Long stakeholderId, String partyType, List<Long> chartOfAccountsIds) {
        // Delete old mappings
        repository.deleteByStakeholderId(stakeholderId);

        // If no chart of accounts IDs provided, just return after deletion
        if (chartOfAccountsIds == null || chartOfAccountsIds.isEmpty()) {
            return;
        }

        // Get the stakeholder entity
        AccountStakeholders stakeholder = stakeholdersRepository.findById(stakeholderId)
                .orElseThrow(() -> new RuntimeException("Stakeholder not found with id: " + stakeholderId));

        // Create new mappings
        List<AccountStakeholderLedgerMapping> newMappings = chartOfAccountsIds.stream()
                .map(coaId -> {
                    ChartOfAccounts chartOfAccounts = chartOfAccountsRepository.findById(coaId)
                            .orElseThrow(() -> new RuntimeException("Chart of Accounts not found with id: " + coaId));

                    AccountStakeholderLedgerMapping mapping = new AccountStakeholderLedgerMapping();
                    mapping.setStakeholder(stakeholder);
                    mapping.setChartOfAccounts(chartOfAccounts);
                    mapping.setPartyType(partyType);
                    mapping.setIsActive(true);
                    return mapping;
                }).toList();

        repository.saveAll(newMappings);
    }

    @Override
    @Transactional
    public void deleteMappingsByStakeholderId(Long stakeholderId) {
        repository.deleteByStakeholderId(stakeholderId);
    }

    private AccountStakeholderLedgerMappingDTO toDTO(AccountStakeholderLedgerMapping entity) {
        AccountStakeholderLedgerMappingDTO dto = new AccountStakeholderLedgerMappingDTO();
        dto.setId(entity.getId());
        dto.setStakeholderId(entity.getStakeholder().getId());
        dto.setPartyType(entity.getPartyType());
        dto.setChartOfAccountsId(entity.getChartOfAccounts().getId());
        dto.setMappingType(entity.getMappingType());
        dto.setTransactionType(entity.getTransactionType());
        dto.setIsActive(entity.getIsActive());

        // Optional: Add stakeholder and chart of accounts details
        if (entity.getStakeholder() != null) {
            dto.setStakeholderCode(entity.getStakeholder().getCode());
            dto.setStakeholderName(entity.getStakeholder().getBusinessName());
        }

        if (entity.getChartOfAccounts() != null) {
            dto.setAccountCode(entity.getChartOfAccounts().getAccountCode());
            dto.setAccountName(entity.getChartOfAccounts().getAccountName());
        }

        return dto;
    }
}