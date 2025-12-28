package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountStakeholderLedgerMappingDTO;

import java.util.List;

public interface AccountStakeholderLedgerMappingService {
    List<AccountStakeholderLedgerMappingDTO> getMappingsByStakeholderId(Long stakeholderId);
    void saveMappings(Long stakeholderId, String partyType, List<Long> chartOfAccountsIds);
    void deleteMappingsByStakeholderId(Long stakeholderId);
}