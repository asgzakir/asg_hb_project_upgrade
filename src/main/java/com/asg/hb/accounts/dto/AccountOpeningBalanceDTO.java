package com.asg.hb.accounts.dto;

import com.asg.hb.common.enums.PartyType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountOpeningBalanceDTO {

    private Long id;

    @NotNull(message = "Fiscal year is required")
    @Min(value = 2000, message = "Fiscal year must be >= 2000")
    @Max(value = 2100, message = "Fiscal year must be <= 2100")
    private Integer fiscalYear;

    @NotNull(message = "Chart of Account is required")
    private Long chartOfAccountsId;
    private String chartOfAccountsName;
    private String chartOfAccountsCode;

    private Long stakeholdersId;
    private String stakeholdersName;

    @NotNull(message = "Party type is required")
    private PartyType partyType;

    private Long costCenterId;
    private String costCenterName;

    @NotNull(message = "Opening debit is required")
    @DecimalMin(value = "0.00", inclusive = true, message = "Opening debit cannot be negative")
    @Digits(integer = 16, fraction = 2, message = "Opening debit must have max 16 digits and 2 decimal places")
    private BigDecimal openingDebit = BigDecimal.ZERO;

    @NotNull(message = "Opening credit is required")
    @DecimalMin(value = "0.00", inclusive = true, message = "Opening credit cannot be negative")
    @Digits(integer = 16, fraction = 2, message = "Opening credit must have max 16 digits and 2 decimal places")
    private BigDecimal openingCredit = BigDecimal.ZERO;

    private BigDecimal netBalance;

    @Size(max = 500, message = "Notes cannot exceed 500 characters")
    private String notes;

    /**
     * Custom validation method that can be called in service layer
     */
    public void validateBusinessRules() {
        // Validate that both debit and credit cannot be greater than zero
        if (openingDebit != null && openingCredit != null) {
            if (openingDebit.compareTo(BigDecimal.ZERO) > 0 &&
                    openingCredit.compareTo(BigDecimal.ZERO) > 0) {
                throw new IllegalArgumentException("Opening debit and credit cannot both be greater than zero. Please enter either debit or credit, not both.");
            }
        }

        // Calculate net balance
        if (openingDebit != null && openingCredit != null) {
            this.netBalance = openingDebit.subtract(openingCredit);
        }

        // Validate fiscal year range
        if (fiscalYear != null && (fiscalYear < 2000 || fiscalYear > 2100)) {
            throw new IllegalArgumentException("Fiscal year must be between 2000 and 2100");
        }
    }
}