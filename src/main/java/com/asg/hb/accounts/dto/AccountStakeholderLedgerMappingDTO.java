package com.asg.hb.accounts.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountStakeholderLedgerMappingDTO {
    private Long id;
    private Long stakeholderId;
    private String stakeholderCode;
    private String stakeholderName;
    private Long chartOfAccountsId;
    private String accountCode;
    private String accountName;
    private String partyType;
    private String mappingType;
    private String transactionType;
    private Boolean isActive;
}