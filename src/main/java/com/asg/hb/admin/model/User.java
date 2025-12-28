package com.asg.hb.admin.model;

import com.asg.hb.common.util.AuditableEntity;
import com.asg.hb.hrm.model.HrmEmployees;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_user_username", columnList = "username"),
        @Index(name = "idx_user_email", columnList = "email"),
        @Index(name = "idx_user_enabled", columnList = "enabled")
})
@Data
@EqualsAndHashCode(callSuper = true)
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class User extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$",
            message = "Username can only contain letters, numbers, hyphens, and underscores")
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s.'-]+$",
            message = "Full name can only contain letters, spaces, dots, hyphens, and apostrophes")
    @Column(nullable = false, length = 100)
    private String fullname;

    @NotBlank(message = "Password is required")
    @Column(nullable = false)
    private String password;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 100, message = "Email cannot exceed 100 characters")
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(nullable = false)
    private boolean enabled = true;

    @NotNull(message = "Employee is required")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private HrmEmployees hrmEmployees;

    @Column(name = "can_approve", nullable = false)
    private boolean canApprove = false;

    @Column(name = "can_reject", nullable = false)
    private boolean canReject = false;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    // Custom constructor without id
    public User(String username, String fullname, String password, String email, Set<Role> roles) {
        this.username = username;
        this.fullname = fullname;
        this.password = password;
        this.email = email;
        this.roles = roles;
    }

    @PrePersist
    @PreUpdate
    protected void validateData() {
        // Trim and clean string fields
        if (username != null) {
            username = username.trim().toLowerCase();
            if (username.isEmpty()) {
                throw new IllegalArgumentException("Username cannot be empty");
            }
        }

        if (fullname != null) {
            fullname = fullname.trim();
            if (fullname.isEmpty()) {
                throw new IllegalArgumentException("Full name cannot be empty");
            }
            // Remove multiple consecutive spaces
            fullname = fullname.replaceAll("\\s+", " ");
        }

        if (email != null) {
            email = email.trim().toLowerCase();
            if (email.isEmpty()) {
                throw new IllegalArgumentException("Email cannot be empty");
            }
        }

        // Validate username format
        if (username != null && !username.matches("^[a-z0-9_-]+$")) {
            throw new IllegalArgumentException("Username can only contain lowercase letters, numbers, hyphens, and underscores");
        }

        // Validate password is not empty (for new users)
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }

        // Initialize roles set if null
        if (roles == null) {
            roles = new HashSet<>();
        }
    }
}