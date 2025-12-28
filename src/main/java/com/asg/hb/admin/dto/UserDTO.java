package com.asg.hb.admin.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long id;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$",
            message = "Username can only contain letters, numbers, hyphens, and underscores")
    private String username;

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s.'-]+$",
            message = "Full name can only contain letters, spaces, dots, hyphens, and apostrophes")
    private String fullname;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    private String email;

    @NotNull(message = "Employee is required")
    private Long employeeId;
    private String employeeName;
    private String employeeCode;

    private String password;

    private boolean enabled = true;

    private boolean canApprove = false;

    private boolean canReject = false;

    private List<Long> roleIds = new ArrayList<>();

    private List<String> roleNames = new ArrayList<>();

    /**
     * Custom business rule validation
     */
    public void validateBusinessRules(boolean isNewUser) {
        // Trim and clean data
        if (username != null) {
            username = username.trim().toLowerCase();
            if (username.isEmpty()) {
                throw new IllegalArgumentException("Username cannot be empty");
            }
            // Additional username validation
            if (username.length() < 3) {
                throw new IllegalArgumentException("Username must be at least 3 characters long");
            }
            if (!username.matches("^[a-z0-9_-]+$")) {
                throw new IllegalArgumentException("Username can only contain lowercase letters, numbers, hyphens, and underscores");
            }
        }

        if (fullname != null) {
            fullname = fullname.trim();
            if (fullname.isEmpty()) {
                throw new IllegalArgumentException("Full name cannot be empty");
            }
            // Remove multiple consecutive spaces
            fullname = fullname.replaceAll("\\s+", " ");

            // Validate full name format
            if (!fullname.matches("^[a-zA-Z\\s.'-]+$")) {
                throw new IllegalArgumentException("Full name can only contain letters, spaces, dots, hyphens, and apostrophes");
            }
        }

        if (email != null) {
            email = email.trim().toLowerCase();
            if (email.isEmpty()) {
                throw new IllegalArgumentException("Email cannot be empty");
            }
            // Basic email format validation
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                throw new IllegalArgumentException("Invalid email format");
            }
        }

        // Password validation for new users
        if (isNewUser) {
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("Password is required for new users");
            }
            validatePasswordStrength(password);
        } else {
            // For updates, only validate password if it's provided
            if (password != null && !password.trim().isEmpty()) {
                validatePasswordStrength(password);
            }
        }

        // Validate that at least one role is assigned (optional business rule)
        if (roleIds != null && roleIds.isEmpty()) {
            // This is a warning, not an error - users can exist without roles
            // but it's recommended to assign at least one role
        }
    }

    /**
     * Validate password strength requirements
     */
    private void validatePasswordStrength(String pwd) {
        if (pwd.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long");
        }
        if (!pwd.matches(".*[A-Z].*")) {
            throw new IllegalArgumentException("Password must contain at least one uppercase letter");
        }
        if (!pwd.matches(".*[a-z].*")) {
            throw new IllegalArgumentException("Password must contain at least one lowercase letter");
        }
        if (!pwd.matches(".*\\d.*")) {
            throw new IllegalArgumentException("Password must contain at least one digit");
        }
    }
}