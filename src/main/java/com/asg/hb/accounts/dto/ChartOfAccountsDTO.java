package com.asg.hb.accounts.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChartOfAccountsDTO {

    private Long id;

    @NotBlank(message = "Account code is required")
    @Size(max = 50, message = "Account code cannot exceed 50 characters")
    private String accountCode;

    @NotBlank(message = "Account name is required")
    @Size(max = 255, message = "Account name cannot exceed 255 characters")
    private String accountName;

    @NotBlank(message = "Account type is required")
    @Size(max = 50, message = "Account type cannot exceed 50 characters")
    private String accountType;

    @Size(max = 50, message = "Parent code cannot exceed 50 characters")
    private String parentCode;

    @Min(value = 0, message = "Level must be non-negative")
    private Integer level;

    private Boolean isHeader;
    private Boolean isControlAccount;

    @Size(max = 50, message = "Control account type cannot exceed 50 characters")
    private String controlAccountType;

    @NotBlank(message = "Normal balance is required")
    @Size(max = 10, message = "Normal balance cannot exceed 10 characters")
    private String normalBalance;

    @DecimalMin(value = "0.0", inclusive = true, message = "Opening balance must be non-negative")
    private BigDecimal openingBalance;

    private BigDecimal currentBalance;
    private String description;
    private Boolean isActive;

    @Min(value = 0, message = "Display order must be non-negative")
    private Integer displayOrder;

    @NotBlank(message = "Ledger type is required")
    @Size(max = 20, message = "Ledger type cannot exceed 20 characters")
    private String ledgerType;

    private Boolean isSystem;
    private Long level1Id;
    private String level1Code;
    private String level1Name;
    private Long level2Id;
    private String level2Code;
    private String level2Name;
    private Long level3Id;
    private String level3Code;
    private String level3Name;
    private Long level4Id;
    private String level4Code;
    private String level4Name;
    private Long level5Id;
    private String level5Code;
    private String level5Name;


    private Boolean hasChildren;

    private String parentName;
    private List<ChartOfAccountsDTO> children;

    public List<ChartOfAccountsDTO> getChildren() {
        if (children == null) {
            children = new ArrayList<>();
        }
        return children;
    }
}