package com.asg.hb.accounts.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountJournalEntryDTO {

    private Long id;

    @Size(max = 50, message = "Code cannot exceed 50 characters")
    private String code;

    @NotNull(message = "Entry date is required")
    private LocalDate entryDate;

    private LocalDateTime documentDate;

    @NotBlank(message = "Entry type is required")
    @Size(max = 50, message = "Entry type cannot exceed 50 characters")
    private String entryType;

    @Size(max = 100, message = "Reference number cannot exceed 100 characters")
    private String referenceNumber;

    @Size(max = 100, message = "Reference type cannot exceed 100 characters")
    private String referenceType;

    @Size(max = 5000, message = "Description cannot exceed 5000 characters")
    private String description;

    // Party Information
    private Long stackHolderId;
    private String stackHolderName;
    private String stackHolderCode;

    @Size(max = 50, message = "Party type cannot exceed 50 characters")
    private String partyType;

    // Additional Information
    @Size(max = 50, message = "Cost center cannot exceed 50 characters")
    private String costCenter;

    // Totals
    @NotNull(message = "Total debit is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Total debit must be zero or positive")
    private BigDecimal totalDebit = BigDecimal.ZERO;

    @NotNull(message = "Total credit is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Total credit must be zero or positive")
    private BigDecimal totalCredit = BigDecimal.ZERO;

    // Approval
    @NotBlank(message = "Status is required")
    @Size(max = 20, message = "Status cannot exceed 20 characters")
    private String status = "DRAFT";

    private Long approverId;
    private String approverName;

    // Journal Entry Lines
    @Valid
    private List<AccountJournalEntryLineDTO> lines = new ArrayList<>();

    // Audit fields
    private LocalDateTime createdAt;
    private Long createdBy;
    private LocalDateTime updatedAt;
    private Long updatedBy;
}