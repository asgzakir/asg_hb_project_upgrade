package com.asg.hb.accounts.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import java.math.BigDecimal;

@Entity
@Table(name = "account_voucher_lines", indexes = {
        @Index(name = "idx_voucher_id", columnList = "voucher_id"),
        @Index(name = "idx_item_id", columnList = "item_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountVoucherLine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voucher_id", nullable = false)
    @ToString.Exclude
    private AccountVoucher voucher;

    @Column(name = "line_number", nullable = false)
    private Integer lineNumber;

    // Item Details
    @Column(name = "item_id")
    private Integer itemId;

    @Column(name = "item_name", nullable = false, length = 255)
    private String itemName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // Quantity & Unit
    @Column(name = "quantity", precision = 15, scale = 3)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "unit", length = 20)
    private String unit;

    // Pricing
    @Column(name = "rate", nullable = false, precision = 15, scale = 2)
    private BigDecimal rate;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "discount_percentage", precision = 5, scale = 2)
    private BigDecimal discountPercentage = BigDecimal.ZERO;

    @Column(name = "discount_amount", precision = 15, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "taxable_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal taxableAmount;

    // Tax Details
    @Column(name = "vat_percentage", precision = 5, scale = 2)
    private BigDecimal vatPercentage = BigDecimal.ZERO;

    @Column(name = "sd_percentage", precision = 5, scale = 2)
    private BigDecimal sdPercentage = BigDecimal.ZERO;

    @Column(name = "vat_amount", precision = 15, scale = 2)
    private BigDecimal vatAmount = BigDecimal.ZERO;

    @Column(name = "sd_amount", precision = 15, scale = 2)
    private BigDecimal sdAmount = BigDecimal.ZERO;

    @Column(name = "total_tax_amount", precision = 15, scale = 2)
    private BigDecimal totalTaxAmount = BigDecimal.ZERO;

    // Line Total
    @Column(name = "line_total", nullable = false, precision = 15, scale = 2)
    private BigDecimal lineTotal;

    // Account Mapping
    @Column(name = "revenue_account_code", length = 20)
    private String revenueAccountCode;

    @Column(name = "expense_account_code", length = 20)
    private String expenseAccountCode;

    @Column(name = "inventory_account_code", length = 20)
    private String inventoryAccountCode;

    // Additional Info
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    // Helper method to calculate line total
    public void calculateLineTotal() {
        if (taxableAmount != null && totalTaxAmount != null) {
            this.lineTotal = taxableAmount.add(totalTaxAmount);
        }
    }

    // Helper method to calculate total tax amount
    public void calculateTotalTaxAmount() {
        BigDecimal vat = (vatAmount != null) ? vatAmount : BigDecimal.ZERO;
        BigDecimal sd = (sdAmount != null) ? sdAmount : BigDecimal.ZERO;
        this.totalTaxAmount = vat.add(sd);
    }
}