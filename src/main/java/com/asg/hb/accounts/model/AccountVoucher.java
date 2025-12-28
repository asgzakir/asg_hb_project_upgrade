package com.asg.hb.accounts.model;

import com.asg.hb.common.util.AuditableEntity;
import com.asg.hb.hrm.model.HrmEmployees;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "account_vouchers", indexes = {
        @Index(name = "idx_voucher_type", columnList = "voucher_type"),
        @Index(name = "idx_voucher_code", columnList = "code"),
        @Index(name = "idx_voucher_date", columnList = "voucher_date"),
        @Index(name = "idx_stack_holder_id", columnList = "stack_holder_id"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_original_voucher", columnList = "original_voucher_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountVoucher extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "voucher_type", nullable = false, length = 50)
    private String voucherType;

    @Column(name = "code", nullable = false, length = 50, unique = true)
    private String code;

    @Column(name = "voucher_date", nullable = false)
    private LocalDate voucherDate;

    // Party Information
    @Column(name = "party_type", length = 20)
    private String partyType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stack_holder_id")
    private AccountStakeholders accountStakeholders;

    // Reference Information
    @Column(name = "reference_number", length = 100)
    private String referenceNumber;

    @Column(name = "reference_date")
    private LocalDate referenceDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    // Financial Details
    @Column(name = "subtotal", precision = 15, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "discount_percentage", precision = 5, scale = 2)
    private BigDecimal discountPercentage = BigDecimal.ZERO;

    @Column(name = "discount_amount", precision = 15, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "tax_amount", precision = 15, scale = 2)
    private BigDecimal taxAmount = BigDecimal.ZERO;

    @Column(name = "other_charges", precision = 15, scale = 2)
    private BigDecimal otherCharges = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;

    // Document Details
    @Column(name = "narration", columnDefinition = "TEXT")
    private String narration;

    @Column(name = "terms_and_conditions", columnDefinition = "TEXT")
    private String termsAndConditions;

    // Status
    @Column(name = "status", length = 20)
    private String status = "DRAFT"; //Draft,Confirm, Void

    @Column(name = "posted_date")
    private LocalDateTime postedDate;

    @Column(name = "cancelled_date")
    private LocalDateTime cancelledDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "void_by")
    private HrmEmployees hrmEmployees;

    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    // Linked Vouchers
    @Column(name = "original_voucher_id")
    private Integer originalVoucherId;

    // Additional Fields
    @Column(name = "cost_center", length = 50)
    private String costCenter;


    // Relationships
    @OneToMany(mappedBy = "voucher", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<AccountVoucherLine> voucherLines = new ArrayList<>();

    @OneToMany(mappedBy = "voucher", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<VoucherTax> voucherTaxes = new ArrayList<>();

    // Helper methods for bidirectional relationships
    public void addVoucherLine(AccountVoucherLine line) {
        voucherLines.add(line);
        line.setVoucher(this);
    }

    public void removeVoucherLine(AccountVoucherLine line) {
        voucherLines.remove(line);
        line.setVoucher(null);
    }

    public void addVoucherTax(VoucherTax tax) {
        voucherTaxes.add(tax);
        tax.setVoucher(this);
    }

    public void removeVoucherTax(VoucherTax tax) {
        voucherTaxes.remove(tax);
        tax.setVoucher(null);
    }
}