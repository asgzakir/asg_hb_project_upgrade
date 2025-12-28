package com.asg.hb.hrm.model;

import com.asg.hb.common.util.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "hrm_employees", indexes = {
        @Index(name = "idx_employee_code", columnList = "code"),
        @Index(name = "idx_employee_email", columnList = "Email"),
        @Index(name = "idx_employee_nid", columnList = "NidNumber"),
        @Index(name = "idx_employee_status", columnList = "status")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class HrmEmployees extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Employee code is required")
    @Size(max = 20, message = "Code cannot exceed 20 characters")
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @NotBlank(message = "Employee name is required")
    @Size(max = 255, message = "Name cannot exceed 255 characters")
    @Column(nullable = false, length = 255)
    private String name;

    @Size(max = 255, message = "Bangla name cannot exceed 255 characters")
    @Column(name = "name_bangla", length = 255)
    private String nameBangla;

    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^(\\+8801|01)[3-9]\\d{8}$", message = "Mobile number must be a valid Bangladeshi number (e.g., 01XXXXXXXXX or +8801XXXXXXXXX)")
    @Size(max = 15, message = "Mobile number cannot exceed 15 characters")
    @Column(name = "mobile_no", length = 15, nullable = false)
    private String mobileNo;

    @Email(message = "Email must be a valid email address")
    @Size(max = 255, message = "Email cannot exceed 255 characters")
    @Column(name = "email", length = 255)
    private String email;

    @Pattern(regexp = "^(Single|Married)$", message = "Marital status must be either 'Single' or 'Married'")
    @Column(name = "marital_status", length = 20)
    private String maritalStatus;

    @Size(max = 255, message = "Spouse name cannot exceed 255 characters")
    @Column(name = "spouse_name", length = 255)
    private String spouseName;

    @Size(max = 255, message = "Father name cannot exceed 255 characters")
    @Column(name = "father_name", length = 255)
    private String fatherName;

    @Size(max = 255, message = "Mother name cannot exceed 255 characters")
    @Column(name = "mother_name", length = 255)
    private String motherName;

    @NotBlank(message = "Gender is required")
    @Pattern(regexp = "^(Male|Female|Other)$", message = "Gender must be 'Male', 'Female', or 'Other'")
    @Column(name = "gender", length = 10, nullable = false)
    private String gender;

    @Past(message = "Date of birth must be in the past")
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Pattern(regexp = "^\\d{10}$|^\\d{13}$|^\\d{17}$", message = "NID number must be 10, 13, or 17 digits")
    @Column(name = "nid_number", length = 20, unique = true)
    private String nidNumber;

    @PastOrPresent(message = "Joining date cannot be in the future")
    @Column(name = "joining_date")
    private LocalDate joiningDate;

    @Pattern(regexp = "^(Permanent|Provision|Contract|Daily Labor|Part-time)$",
            message = "Employee type must be one of: Permanent, Provision, Contract, Daily Labor, Part-time")
    @Column(name = "employee_type", length = 50)
    private String employeeType;

    @Size(max = 500, message = "Present address cannot exceed 500 characters")
    @Column(name = "present_address", length = 500)
    private String presentAddress;

    @Size(max = 500, message = "Permanent address cannot exceed 500 characters")
    @Column(name = "permanent_address", length = 500)
    private String permanentAddress;

    @Size(max = 255, message = "Emergency contact name cannot exceed 255 characters")
    @Column(name = "emergency_contact_name", length = 255)
    private String emergencyContactName;

    @Pattern(regexp = "^(\\+8801|01)[3-9]\\d{8}$", message = "Emergency contact number must be a valid Bangladeshi number")
    @Size(max = 15, message = "Emergency contact number cannot exceed 15 characters")
    @Column(name = "emergency_contact_number", length = 15)
    private String emergencyContactNumber;

    @Column(nullable = false)
    private Boolean status = true;

    @NotNull(message = "Department is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id",nullable = false)
    private HrmDepartments departments;

    @NotNull(message = "Designation is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "designation_id",nullable = false)
    private HrmDesignations designations;

    @PrePersist
    @PreUpdate
    protected void validateData() {
        if (status == null) {
            status = true;
        }

        // Validate age if date of birth is provided
        if (dateOfBirth != null) {
            int age = LocalDate.now().getYear() - dateOfBirth.getYear();
            if (age < 18) {
                throw new IllegalArgumentException("Employee must be at least 18 years old");
            }
            if (age > 100) {
                throw new IllegalArgumentException("Invalid date of birth");
            }
        }

        // Validate joining date is after date of birth
        if (dateOfBirth != null && joiningDate != null && joiningDate.isBefore(dateOfBirth)) {
            throw new IllegalArgumentException("Joining date cannot be before date of birth");
        }
    }
}