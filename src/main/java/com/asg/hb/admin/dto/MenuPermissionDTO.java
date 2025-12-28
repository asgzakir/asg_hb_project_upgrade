package com.asg.hb.admin.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MenuPermissionDTO {

    private Long id;

    @NotNull(message = "Menu is required")
    private Long menuId;
    private String menuName;

    @NotNull(message = "Role is required")
    private Long roleId;
    private String roleName;

    private boolean canView;
    private boolean canCreate;
    private boolean canEdit;
    private boolean canDelete;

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