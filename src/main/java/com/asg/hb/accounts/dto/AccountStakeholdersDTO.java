package com.asg.hb.accounts.dto;

import com.asg.hb.common.util.ApprovalStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountStakeholdersDTO {

    private Long id;

    @Size(max = 50, message = "Code cannot exceed 50 characters")
    private String code;

    @NotBlank(message = "Business name is required")
    @Size(max = 200, message = "Business name cannot exceed 200 characters")
    private String businessName;

    @NotBlank(message = "Business name (Bangla) is required")
    @Size(max = 200, message = "Business name (Bangla) cannot exceed 200 characters")
    private String businessNameBangla;

    @NotBlank(message = "Proprietor name (Bangla) is required")
    @Size(max = 200, message = "Proprietor name (Bangla) cannot exceed 200 characters")
    private String proNameBangla;

    @NotBlank(message = "Contact number 1 is required")
    @Size(max = 20, message = "Contact number cannot exceed 20 characters")
    private String contactNo1;

    @Size(max = 20, message = "Contact number cannot exceed 20 characters")
    private String contactNo2;

    @Size(max = 20, message = "NID cannot exceed 20 characters")
    private String nid;

    @DecimalMin(value = "0.0", inclusive = true, message = "Credit limit must be non-negative")
    private BigDecimal creditLimit;

    private Long refCustomerId;

    @Size(max = 100, message = "Reference name cannot exceed 100 characters")
    private String refName;

    @Size(max = 20, message = "Reference contact cannot exceed 20 characters")
    private String refContactNo;

    private String remarks;
    private String comments;

    // Customer Type Classification
    @NotBlank(message = "Business party type is required")
    @Size(max = 20, message = "Business party type cannot exceed 20 characters")
    private String businessPartyType;

    private Long customerTypeId;
    private String customerTypeName;
    private Long customerSubTypeId;
    private String customerSubTypeName;

    // Business Location
    @NotNull(message = "Division is required")
    private Long divisionId;
    private String divisionName;

    @NotNull(message = "Area is required")
    private Long areaId;
    private String areaName;

    @NotNull(message = "Market is required")
    private Long marketId;
    private String marketName;

    // Address Details
    @NotNull(message = "Division (address) is required")
    private Long divisionAddressId;
    private String divisionAddressName;

    @NotNull(message = "District is required")
    private Long districtId;
    private String districtName;

    @NotNull(message = "Upazila is required")
    private Long upazilaId;
    private String upazilaName;

    @NotNull(message = "Thana is required")
    private Long thanaId;
    private String thanaName;

    @Size(max = 50, message = "House number cannot exceed 50 characters")
    private String houseNo;

    @Size(max = 50, message = "Road number cannot exceed 50 characters")
    private String roadNo;

    @Size(max = 200, message = "Address line 1 cannot exceed 200 characters")
    private String addressLine1;

    @Size(max = 200, message = "Address line 2 cannot exceed 200 characters")
    private String addressLine2;

    @Size(max = 500, message = "Profile picture path cannot exceed 500 characters")
    private String profilePicture;

    private ApprovalStatus approvedStatus;
    private LocalDateTime approvedDate;
    private Long approvedById;
    private String approvedByName;
    private Boolean status;

    // Chart of Accounts mapping
    private List<Long> chartOfAccountsIds;
}