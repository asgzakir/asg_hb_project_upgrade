package com.asg.hb.accounts.model;

import com.asg.hb.common.util.AuditableEntity;
import com.asg.hb.hrm.model.HrmEmployees;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "account_journal_entries", indexes = {
        @Index(name = "idx_entry_date", columnList = "entry_date"),
        @Index(name = "idx_stack_holder", columnList = "stack_holder_id"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_entry_type", columnList = "entry_type"),
        @Index(name = "idx_code", columnList = "code")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountJournalEntry extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Journal entry code is required")
    @Size(max = 50, message = "Code cannot exceed 50 characters")
    @Column(name = "code", unique = true, nullable = false, length = 50)
    private String code;

    @NotNull(message = "Entry date is required")
    @Column(name = "entry_date", nullable = false)
    private LocalDate entryDate;

    @Column(name = "document_date")
    private LocalDateTime documentDate;

    @NotBlank(message = "Entry type is required")
    @Size(max = 50, message = "Entry type cannot exceed 50 characters")
    @Column(name = "entry_type", nullable = false, length = 50)
    private String entryType; // SALE, PURCHASE, PAYMENT, RECEIPT, etc.

    @Size(max = 100, message = "Reference number cannot exceed 100 characters")
    @Column(name = "reference_number", length = 100)
    private String referenceNumber; //Voucher document number

    @Size(max = 100, message = "Reference type cannot exceed 100 characters")
    @Column(name = "reference_type", length = 100)
    private String referenceType; // SALES_VOUCHER, SALES_RETURN, PURCHASE_VOUCHER, PURCHASE_RETURN, PAYMENT_VOUCHER, RECEIPT_VOUCHER, EXPENSE_VOUCHER, etc.

    @Size(max = 5000, message = "Description cannot exceed 5000 characters")
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // Party Information
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stack_holder_id")
    private AccountStakeholders accountStakeholders;

    @Size(max = 50, message = "Party type cannot exceed 50 characters")
    @Column(name = "party_type", length = 50)
    private String partyType; // Customer, Vendor, Non Customer, Employee

    // Additional Information
    @Size(max = 50, message = "Cost center cannot exceed 50 characters")
    @Column(name = "cost_center", length = 50)
    private String costCenter;

    // Totals
    @NotNull(message = "Total debit is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Total debit must be zero or positive")
    @Column(name = "total_debit", precision = 15, scale = 2)
    private BigDecimal totalDebit = BigDecimal.ZERO;

    @NotNull(message = "Total credit is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Total credit must be zero or positive")
    @Column(name = "total_credit", precision = 15, scale = 2)
    private BigDecimal totalCredit = BigDecimal.ZERO;

    // Approval
    @NotBlank(message = "Approval status is required")
    @Size(max = 20, message = "Status cannot exceed 20 characters")
    @Column(name = "approval_status", length = 20)
    private String status = "DRAFT"; // DRAFT, POSTED, REJECTED, APPROVED, VOID

    //Approval Id link to user table employee id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_id")
    private HrmEmployees hrmEmployees;

    // One-to-Many relationship with journal entry lines
    @OneToMany(mappedBy = "journalEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AccountJournalEntryLines> lines = new ArrayList<>();

    // Helper methods
    public void addLine(AccountJournalEntryLines line) {
        lines.add(line);
        line.setJournalEntry(this);
    }

    public void removeLine(AccountJournalEntryLines line) {
        lines.remove(line);
        line.setJournalEntry(null);
    }

    @PrePersist
    protected void onCreate() {
        if (status == null) {
            status = "DRAFT";
        }
        if (totalDebit == null) {
            totalDebit = BigDecimal.ZERO;
        }
        if (totalCredit == null) {
            totalCredit = BigDecimal.ZERO;
        }
    }
}