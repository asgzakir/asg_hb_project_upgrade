package com.asg.hb.accounts.model;

import com.asg.hb.common.enums.PeriodNumber;
import com.asg.hb.common.enums.PeriodStatus;
import com.asg.hb.common.util.PeriodNumberConverter;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Month;

@Entity
@Table(name = "account_periods",
        indexes = {
                @Index(name = "idx_fiscal_year", columnList = "fiscal_year"),
                @Index(name = "idx_period_number", columnList = "period_number"),
                @Index(name = "idx_status", columnList = "status")
        },
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_fiscal_period",
                        columnNames = {"fiscal_year", "period_number"}
                )
        })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountPeriod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Fiscal year is required")
    @Min(value = 1900, message = "Fiscal year cannot be before 1900")
    @Max(value = 3000, message = "Fiscal year cannot be after 3000")
    @Column(name = "fiscal_year", nullable = false)
    private Integer fiscalYear;

    @NotNull(message = "Period number is required")
    @Convert(converter = PeriodNumberConverter.class)
    @Column(name = "period_number", nullable = false)
    private PeriodNumber periodNumber;

    @NotBlank(message = "Period name is required")
    @Size(max = 20, message = "Period name cannot exceed 20 characters")
    @Column(name = "period_name", length = 20, nullable = false)
    private String periodName; // Auto-set from periodNumber

    @NotNull(message = "Start date is required")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20, nullable = false)
    private PeriodStatus status = PeriodStatus.OPEN;

    @Column(name = "closed_by")
    private Long closedBy;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Size(max = 255, message = "Notes cannot exceed 255 characters")
    @Column(name = "notes")
    private String notes;

    // Status helper methods
    public boolean isOpen() {
        return PeriodStatus.OPEN.equals(this.status);
    }

    public boolean isClosed() {
        return PeriodStatus.CLOSED.equals(this.status);
    }

    public boolean isLocked() {
        return PeriodStatus.LOCKED.equals(this.status);
    }

    public void close(Long userId) {
        this.status = PeriodStatus.CLOSED;
        this.closedBy = userId;
        this.closedAt = LocalDateTime.now();
    }

    public void lock() {
        this.status = PeriodStatus.LOCKED;
    }

    public void reopen() {
        if (this.status == PeriodStatus.LOCKED) {
            throw new IllegalStateException("Cannot reopen a locked period");
        }
        this.status = PeriodStatus.OPEN;
        this.closedBy = null;
        this.closedAt = null;
    }

    // Automatically set startDate, endDate, and periodName from periodNumber
    public void setMonthDates() {
        if (fiscalYear == null || periodNumber == null) {
            throw new IllegalStateException("Fiscal year and period number must be set");
        }

        Month month = periodNumber.toJavaMonth();
        this.startDate = LocalDate.of(fiscalYear, month, 1);
        this.endDate = this.startDate.withDayOfMonth(this.startDate.lengthOfMonth());
        this.periodName = periodNumber.getName();
    }

    // Validate start/end dates
    @PrePersist
    @PreUpdate
    public void validateDates() {
        if (endDate.isBefore(startDate)) {
            throw new IllegalStateException("End date cannot be before start date");
        }
    }
}
