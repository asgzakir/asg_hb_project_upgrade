package com.asg.hb.admin.model;

import com.asg.hb.common.util.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(name = "menu_permissions",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"menu_id", "role_id"},
                name = "uk_menu_role"
        ),
        indexes = {
                @Index(name = "idx_menu_permission_menu", columnList = "menu_id"),
                @Index(name = "idx_menu_permission_role", columnList = "role_id")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
@ToString(exclude = {"menu", "role"})
@EqualsAndHashCode(exclude = {"menu", "role"}, callSuper = true)
public class MenuPermission extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Menu is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_id", nullable = false)
    private Menu menu;

    @NotNull(message = "Role is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean canView = true;

    @Column(nullable = false)
    private boolean canCreate = false;

    @Column(nullable = false)
    private boolean canEdit = false;

    @Column(nullable = false)
    private boolean canDelete = false;

    public MenuPermission(Menu menu, Role role, boolean canView, boolean canCreate,
                          boolean canEdit, boolean canDelete) {
        this.menu = menu;
        this.role = role;
        this.canView = canView;
        this.canCreate = canCreate;
        this.canEdit = canEdit;
        this.canDelete = canDelete;
    }

    @PrePersist
    @PreUpdate
    protected void validatePermissions() {
        // Business rule: If no permissions are granted, at least canView should be true
        if (!canView && !canCreate && !canEdit && !canDelete) {
            canView = true;
        }
    }

    /**
     * Custom validation: At least one permission must be granted
     */
    @AssertTrue(message = "At least one permission (View, Create, Edit, or Delete) must be granted")
    public boolean isAtLeastOnePermissionGranted() {
        return canView || canCreate || canEdit || canDelete;
    }

    /**
     * Business logic: Create, Edit, Delete permissions require View permission
     */
    @AssertTrue(message = "View permission is required when Create, Edit, or Delete permission is granted")
    public boolean isViewPermissionGrantedWhenOthersAre() {
        if (canCreate || canEdit || canDelete) {
            return canView;
        }
        return true;
    }
}