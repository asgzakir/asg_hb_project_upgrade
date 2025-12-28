package com.asg.hb.accounts.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountJournalEntryLineDTO {

    private Long id;
    private Long journalEntryId;

    @NotNull(message = "Line number is required")
    private Integer lineNumber;

    @NotNull(message = "Entry date is required")
    private LocalDate entryDate;

    // Account Information - Level 1 (Account Ledger Type)
//    @NotNull(message = "Account ledger type is required")
    private Long accountLedgerTypeId;
    private String accountLedgerTypeCode;
    private String accountLedgerTypeName;

    // Account Information - Level 2 (Account Group)
//    @NotNull(message = "Account group is required")
    private Long accountGroupId;
    private String accountGroupCode;
    private String accountGroupName;

    // Account Information - Level 3 (Account Subgroup)
//    @NotNull(message = "Account subgroup is required")
    private Long accountSubgroupId;
    private String accountSubgroupCode;
    private String accountSubgroupName;

    // Account Information - Level 4 (Account Ledger)
    @NotNull(message = "Account ledger is required")
    private Long accountLedgerId;
    private String accountLedgerCode;
    private String accountLedgerName;

    // Account Information - Level 5 (Account Subledger)
    @NotNull(message = "Account subledger is required")
    private Long accountSubledgerId;
    private String accountSubledgerCode;
    private String accountSubledgerName;

    // Party Information
    private Long stackHolderId;
    private String stackHolderName;
    private String stackHolderCode;

    @Size(max = 50, message = "Party type cannot exceed 50 characters")
    private String partyType;

    // Location Information
    private Long divisionId;
    private String divisionName;

    private Long areaId;
    private String areaName;

    private Long marketId;
    private String marketName;

    private Long subsidiaryId;
    private String subsidiaryName;

    // Transaction Details
    @Size(max = 5000, message = "Description cannot exceed 5000 characters")
    private String description;

    @NotNull(message = "Debit amount is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Debit amount must be zero or positive")
    private BigDecimal debitAmount = BigDecimal.ZERO;

    @NotNull(message = "Credit amount is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Credit amount must be zero or positive")
    private BigDecimal creditAmount = BigDecimal.ZERO;

    // Additional Information
    @Size(max = 50, message = "Cost center cannot exceed 50 characters")
    private String costCenter;
}