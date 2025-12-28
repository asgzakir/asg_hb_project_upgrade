package com.asg.hb.accounts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountPolicyDTO {

    private Long id;

    @Size(max = 50, message = "Code cannot exceed 50 characters")
    private String code;

    @NotBlank(message = "Voucher type is required")
    @Size(max = 255, message = "Voucher type cannot exceed 255 characters")
    private String voucherType;

    @NotEmpty(message = "At least one Chart of Accounts must be selected")
    private List<Long> chartOfAccountsIds;

    private String chartOfAccountsNames; // Comma-separated names for display

    @Size(max = 255, message = "Remarks cannot exceed 255 characters")
    private String remarks;
}