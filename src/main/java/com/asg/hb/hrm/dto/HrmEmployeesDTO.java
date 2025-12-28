package com.asg.hb.hrm.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HrmEmployeesDTO {

    private Long id;

    @Size(max = 20, message = "Code cannot exceed 20 characters")
    private String code;

    @NotBlank(message = "Employee name is required")
    @Size(min = 2, max = 255, message = "Name must be between 2 and 255 characters")
    private String name;

    @Size(max = 255, message = "Bangla name cannot exceed 255 characters")
    private String nameBangla;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^(\\+8801|01)[3-9]\\d{8}$",
            message = "Mobile number must be a valid Bangladeshi number (e.g., 01XXXXXXXXX)")
    @Size(max = 15, message = "Mobile number cannot exceed 15 characters")
    private String mobileNo;

    @Email(message = "Please provide a valid email address")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    private String email;

    @Pattern(regexp = "^(Single|Married)?$",
            message = "Marital status must be either 'Single' or 'Married'")
    private String maritalStatus;

    @Size(max = 255, message = "Spouse name cannot exceed 255 characters")
    private String spouseName;

    @Size(max = 255, message = "Father name cannot exceed 255 characters")
    private String fatherName;

    @Size(max = 255, message = "Mother name cannot exceed 255 characters")
    private String motherName;

    @NotBlank(message = "Gender is required")
    @Pattern(regexp = "^(Male|Female|Other)?$",
            message = "Gender must be 'Male', 'Female', or 'Other'")
    private String gender;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @Pattern(regexp = "^\\d{10}$|^\\d{13}$|^\\d{17}$",
            message = "NID number must be 10, 13, or 17 digits")
    private String nidNumber;

    @PastOrPresent(message = "Joining date cannot be in the future")
    private LocalDate joiningDate;

    @Pattern(regexp = "^(Permanent|Provision|Contract|Daily Labor|Part-time)?$",
            message = "Invalid employee type")
    private String employeeType;

    @Size(max = 500, message = "Present address cannot exceed 500 characters")
    private String presentAddress;

    @Size(max = 500, message = "Permanent address cannot exceed 500 characters")
    private String permanentAddress;

    @Size(max = 255, message = "Emergency contact name cannot exceed 255 characters")
    private String emergencyContactName;

    @Pattern(regexp = "^(\\+8801|01)[3-9]\\d{8}$",
            message = "Emergency contact number must be a valid Bangladeshi number")
    @Size(max = 15, message = "Emergency contact number cannot exceed 15 characters")
    private String emergencyContactNumber;

    private Boolean status;

    @NotNull(message = "Department is required")
    private Long departmentsId;
    private String departmentsName;

    @NotNull(message = "Designation is required")
    private Long designationsId;
    private String designationsName;

    // Custom validation method that can be called in service layer
    public void validateBusinessRules() {
        // Check age if date of birth is provided
        if (dateOfBirth != null) {
            int age = LocalDate.now().getYear() - dateOfBirth.getYear();
            if (age < 18) {
                throw new IllegalArgumentException("Employee must be at least 18 years old");
            }
            if (age > 100) {
                throw new IllegalArgumentException("Invalid date of birth - employee would be over 100 years old");
            }
        }

        // Validate joining date is after date of birth
        if (dateOfBirth != null && joiningDate != null && joiningDate.isBefore(dateOfBirth)) {
            throw new IllegalArgumentException("Joining date cannot be before date of birth");
        }

        // If married, spouse name should ideally be provided (warning, not error)
        if ("Married".equals(maritalStatus) && (spouseName == null || spouseName.trim().isEmpty())) {
            // This is a soft validation - can be logged or shown as warning
        }
    }
}