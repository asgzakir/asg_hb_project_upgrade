package com.asg.hb.admin.model;

import com.asg.hb.common.util.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "roles",
        indexes = {
                @Index(name = "idx_role_name", columnList = "name")
        })
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Role extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Role name is required")
    @Size(min = 2, max = 50, message = "Role name must be between 2 and 50 characters")
    @Column(nullable = false, unique = true, length = 50)
    private String name; // e.g. ADMIN, USER, MANAGER

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Column(length = 500)
    private String description;

    public Role(String name) {
        this.name = name;
    }

    @PrePersist
    @PreUpdate
    protected void validateAndNormalize() {
        // Remove "ROLE_" prefix if provided (Spring Security adds it automatically)
        if (name != null && name.startsWith("ROLE_")) {
            name = name.substring(5);
        }

        // Trim whitespace
        if (name != null) {
            name = name.trim();
        }
        if (description != null) {
            description = description.trim();
        }
    }

    /**
     * Custom validation: Role name should not contain spaces
     */
    @AssertTrue(message = "Role name cannot contain spaces. Use underscores instead")
    public boolean isNameWithoutSpaces() {
        if (name == null) return true;
        return !name.contains(" ");
    }

    /**
     * Custom validation: Reserved role names
     */
    @AssertTrue(message = "This role name is reserved by the system")
    public boolean isNotReservedName() {
        if (name == null) return true;

        // List of reserved names that shouldn't be used
        String[] reserved = {"SYSTEM", "ROOT", "SUPERADMIN", "ANONYMOUS"};
        for (String res : reserved) {
            if (name.equalsIgnoreCase(res)) {
                return false;
            }
        }
        return true;
    }
}