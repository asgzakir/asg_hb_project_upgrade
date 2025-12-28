package com.asg.hb.admin.model;

import com.asg.hb.common.util.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "menus", indexes = {
        @Index(name = "idx_menu_url", columnList = "url"),
        @Index(name = "idx_menu_parent", columnList = "parent_id"),
        @Index(name = "idx_menu_order", columnList = "display_order"),
        @Index(name = "idx_menu_active", columnList = "active")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"parent", "children"})
@EqualsAndHashCode(exclude = {"parent", "children"}, callSuper = true)
public class Menu extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Menu name is required")
    @Size(min = 2, max = 100, message = "Menu name must be between 2 and 100 characters")
    @Column(nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Menu URL is required")
    @Size(max = 200, message = "URL cannot exceed 200 characters")
    @Column(nullable = false, length = 200, unique = true)
    private String url;

    @Size(max = 50, message = "Icon class cannot exceed 50 characters")
    @Column(length = 50)
    private String icon;

    @NotNull(message = "Display order is required")
    @Min(value = 0, message = "Display order must be 0 or greater")
    @Max(value = 9999, message = "Display order cannot exceed 9999")
    @Column(name = "display_order", columnDefinition = "integer default 0")
    private Integer displayOrder = 0;

    @Column(nullable = false)
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Menu parent;

    @OneToMany(mappedBy = "parent", fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    private List<Menu> children = new ArrayList<>();

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Column(length = 500)
    private String description;

    public Menu(String name, String url, String icon, Integer displayOrder, Menu parent, String description) {
        this.name = name;
        this.url = url;
        this.icon = icon;
        this.displayOrder = displayOrder != null ? displayOrder : 0;
        this.parent = parent;
        this.description = description;
    }

    @PrePersist
    @PreUpdate
    protected void validateData() {
        // Ensure display order is not null
        if (displayOrder == null) {
            displayOrder = 0;
        }

        // Validate that a menu cannot be its own parent
        if (parent != null && parent.getId() != null && parent.getId().equals(this.id)) {
            throw new IllegalArgumentException("A menu cannot be its own parent");
        }

        // Validate circular reference (menu cannot have itself in parent chain)
        if (parent != null) {
            Menu currentParent = parent;
            int depth = 0;
            while (currentParent != null && depth < 10) {
                if (currentParent.getId() != null && currentParent.getId().equals(this.id)) {
                    throw new IllegalArgumentException("Circular parent reference detected");
                }
                currentParent = currentParent.getParent();
                depth++;
            }

            // Limit menu hierarchy depth to 5 levels
            if (depth >= 5) {
                throw new IllegalArgumentException("Menu hierarchy cannot exceed 5 levels");
            }
        }

        // Trim whitespace from string fields
        if (name != null) {
            name = name.trim();
        }
        if (url != null) {
            url = url.trim();
        }
        if (icon != null && !icon.trim().isEmpty()) {
            icon = icon.trim();
        } else {
            icon = null; // Set to null if empty
        }
        if (description != null && !description.trim().isEmpty()) {
            description = description.trim();
        } else {
            description = null; // Set to null if empty
        }
    }
}