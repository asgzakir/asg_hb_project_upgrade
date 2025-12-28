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
public class MenuDTO {

    private Long id;

    @NotBlank(message = "Menu name is required")
    @Size(min = 2, max = 100, message = "Menu name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Menu URL is required")
    @Size(max = 200, message = "URL cannot exceed 200 characters")
    private String url;

    @Size(max = 50, message = "Icon class cannot exceed 50 characters")
    private String icon;

    @NotNull(message = "Display order is required")
    @Min(value = 0, message = "Display order must be 0 or greater")
    @Max(value = 9999, message = "Display order cannot exceed 9999")
    private Integer displayOrder;

    private boolean active;

    private Long parentId;

    private String parentName;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    private List<MenuDTO> children = new ArrayList<>();

    /**
     * Custom business rule validation
     */
    public void validateBusinessRules() {
        // Validate that a menu cannot be its own parent
        if (parentId != null && id != null && parentId.equals(id)) {
            throw new IllegalArgumentException("A menu cannot be its own parent");
        }

        // Trim and clean data
        if (name != null) {
            name = name.trim();
            if (name.isEmpty()) {
                throw new IllegalArgumentException("Menu name cannot be empty");
            }
        }

        if (url != null) {
            url = url.trim();
            if (url.isEmpty()) {
                throw new IllegalArgumentException("URL cannot be empty");
            }
        }

        // Clean icon field
        if (icon != null) {
            icon = icon.trim();
            if (icon.isEmpty()) {
                icon = null;
            }
        }

        // Clean description field
        if (description != null) {
            description = description.trim();
            if (description.isEmpty()) {
                description = null;
            }
        }

        // Validate display order
        if (displayOrder == null) {
            displayOrder = 0;
        }
    }
}