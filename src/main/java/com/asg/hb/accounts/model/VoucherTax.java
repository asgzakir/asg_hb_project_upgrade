package com.asg.hb.accounts.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import java.math.BigDecimal;

@Entity
@Table(name = "voucher_taxes", indexes = {
        @Index(name = "idx_voucher_id", columnList = "voucher_id"),
        @Index(name = "idx_tax_type", columnList = "tax_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VoucherTax {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "voucher_id", nullable = false)
    @ToString.Exclude
    private AccountVoucher voucher;

    // Tax Details
    @Column(name = "tax_type", nullable = false, length = 50)
    private String taxType;

    @Column(name = "tax_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal taxPercentage;

    @Column(name = "taxable_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal taxableAmount;

    @Column(name = "tax_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal taxAmount;

    // Account Mapping
    @Column(name = "tax_account_code", nullable = false, length = 20)
    private String taxAccountCode;

    // Helper method to calculate tax amount
    public void calculateTaxAmount() {
        if (taxableAmount != null && taxPercentage != null) {
            this.taxAmount = taxableAmount.multiply(taxPercentage).divide(new BigDecimal("100"));
        }
    }
}