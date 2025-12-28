package com.asg.hb.admin.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleDTO {

    private Long id;

    @NotBlank(message = "Role name is required")
    @Size(min = 2, max = 50, message = "Role name must be between 2 and 50 characters")
    private String name;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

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

    /**
     * Custom validation: Role name should not start with ROLE_ prefix
     */
    @AssertTrue(message = "Do not include 'ROLE_' prefix - Spring Security adds it automatically")
    public boolean isNameWithoutRolePrefix() {
        if (name == null) return true;
        return !name.startsWith("ROLE_");
    }
}