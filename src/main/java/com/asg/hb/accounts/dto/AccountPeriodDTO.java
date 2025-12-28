package com.asg.hb.accounts.dto;

import com.asg.hb.common.enums.PeriodNumber;
import com.asg.hb.common.enums.PeriodStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountPeriodDTO {

    private Long id;

    @NotNull(message = "Fiscal year is required")
    @Min(value = 1900, message = "Fiscal year cannot be before 1900")
    @Max(value = 3000, message = "Fiscal year cannot be after 3000")
    private Integer fiscalYear;

    @NotNull(message = "Period number is required")
    private PeriodNumber periodNumber;

    private String periodName;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @NotNull(message = "Status is required")
    private PeriodStatus status;

    private Long closedBy;
    private String closedByName;

    private LocalDateTime closedAt;

    @Size(max = 255, message = "Notes cannot exceed 255 characters")
    private String notes;

    /**
     * Custom validation method that can be called in service layer
     */
    public void validateBusinessRules() {
        // Validate that end date is not before start date
        if (startDate != null && endDate != null) {
            if (endDate.isBefore(startDate)) {
                throw new IllegalArgumentException("End date cannot be before start date");
            }
        }

        // Validate fiscal year range
        if (fiscalYear != null && (fiscalYear < 1900 || fiscalYear > 3000)) {
            throw new IllegalArgumentException("Fiscal year must be between 1900 and 3000");
        }

        // Validate that locked periods cannot be reopened
        if (status == PeriodStatus.LOCKED) {
            // Additional validation can be added in service layer
        }
    }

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
}