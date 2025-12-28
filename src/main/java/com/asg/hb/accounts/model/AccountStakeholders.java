package com.asg.hb.accounts.model;

import com.asg.hb.common.util.AuditableEntity;
import com.asg.hb.common.util.ApprovalStatus;
import com.asg.hb.admin.model.User;
import com.asg.hb.sales.model.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "account_stakeholders", indexes = {
        @Index(name = "idx_stakeholder_code", columnList = "code"),
        @Index(name = "idx_stakeholder_business_party_type", columnList = "business_party_type"),
        @Index(name = "idx_stakeholder_contact_no1", columnList = "contact_no1"),
        @Index(name = "idx_stakeholder_approval_status", columnList = "approved_status")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class AccountStakeholders extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Stakeholder code is required")
    @Size(max = 50, message = "Code cannot exceed 50 characters")
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @NotBlank(message = "Business name is required")
    @Size(max = 200, message = "Business name cannot exceed 200 characters")
    @Column(name = "business_name", nullable = false, length = 200)
    private String businessName;

    @NotBlank(message = "Business name (Bangla) is required")
    @Size(max = 200, message = "Business name (Bangla) cannot exceed 200 characters")
    @Column(name = "business_name_bangla", length = 200)
    private String businessNameBangla;

    @NotBlank(message = "Proprietor name (Bangla) is required")
    @Size(max = 200, message = "Proprietor name (Bangla) cannot exceed 200 characters")
    @Column(name = "pro_name_bangla", length = 200)
    private String proNameBangla;

    @NotBlank(message = "Contact number 1 is required")
    @Size(max = 20, message = "Contact number cannot exceed 20 characters")
    @Column(name = "contact_no1", nullable = false, length = 20)
    private String contactNo1;

    @Size(max = 20, message = "Contact number cannot exceed 20 characters")
    @Column(name = "contact_no2", length = 20)
    private String contactNo2;

    @Size(max = 20, message = "NID cannot exceed 20 characters")
    @Column(length = 20)
    private String nid;

    @DecimalMin(value = "0.0", inclusive = true, message = "Credit limit must be non-negative")
    @Column(name = "credit_limit", precision = 15, scale = 2)
    private BigDecimal creditLimit;

    @Column(name = "ref_customer_id")
    private Long refCustomerId;

    @Size(max = 100, message = "Reference name cannot exceed 100 characters")
    @Column(name = "ref_name", length = 100)
    private String refName;

    @Size(max = 20, message = "Reference contact cannot exceed 20 characters")
    @Column(name = "ref_contact_no", length = 20)
    private String refContactNo;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(columnDefinition = "TEXT")
    private String comments;

    @NotBlank(message = "Business party type is required")
    @Size(max = 20, message = "Business party type cannot exceed 20 characters")
    @Column(name = "business_party_type", length = 20, nullable = false)
    private String businessPartyType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_type_id")
    private SetupCustomerTypes setupCustomerTypes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_sub_type_id")
    private SetupCustomerSubTypes setupCustomerSubTypes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "division_id")
    private SetupDivisions division;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "area_id")
    private SetupAreas area;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "market_id")
    private SetupMarkets market;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "division_address_id")
    private SetupDivisions divisionAddress;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id")
    private SetupDistricts district;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "upazila_id")
    private SetupUpazilas upazila;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "thana_id")
    private SetupThanas thana;

    @Size(max = 50, message = "House number cannot exceed 50 characters")
    @Column(name = "house_no", length = 50)
    private String houseNo;

    @Size(max = 50, message = "Road number cannot exceed 50 characters")
    @Column(name = "road_no", length = 50)
    private String roadNo;

    @Size(max = 200, message = "Address line 1 cannot exceed 200 characters")
    @Column(name = "address_line1", length = 200)
    private String addressLine1;

    @Size(max = 200, message = "Address line 2 cannot exceed 200 characters")
    @Column(name = "address_line2", length = 200)
    private String addressLine2;

    @Size(max = 500, message = "Profile picture path cannot exceed 500 characters")
    @Column(name = "profile_picture", length = 500)
    private String profilePicture;

    @Enumerated(EnumType.STRING)
    @Column(name = "approved_status", length = 20)
    private ApprovalStatus approvedStatus = ApprovalStatus.PROGRESS;

    @Column(name = "approved_date")
    private LocalDateTime approvedDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column(nullable = false)
    private Boolean status = true;

    @PrePersist
    protected void onCreate() {
        if (status == null) {
            status = true;
        }
        if (approvedStatus == null) {
            approvedStatus = ApprovalStatus.PROGRESS;
        }
    }
}