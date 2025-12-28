package com.asg.hb.admin.config;

import com.asg.hb.admin.model.Role;
import com.asg.hb.admin.repository.RoleRepository;
import com.asg.hb.admin.service.MenuPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component("menuPermission")
@RequiredArgsConstructor
public class MenuPermissionHelper {

    private final MenuPermissionService menuPermissionService;
    private final RoleRepository roleRepository;

    // 🔹 Generic permission check (view/create/edit/delete)
    public boolean hasPermission(Long menuId, String permissionType) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        // Get role names from Spring Security context
        List<String> roleNames = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.startsWith("ROLE_") ? role.substring(5) : role) // remove ROLE_ prefix
                .collect(Collectors.toList());

        // Map role names → role IDs
        List<Long> roleIds = roleRepository.findByNameIn(roleNames).stream()
                .map(Role::getId)
                .collect(Collectors.toList());

        if (roleIds.isEmpty()) {
            return false;
        }

        return menuPermissionService.hasPermission(menuId, roleIds, permissionType);
    }

    // 🔹 Convenience wrappers for use in Thymeleaf
    public boolean canView(Long menuId) {
        return hasPermission(menuId, "view");
    }

    public boolean canCreate(Long menuId) {
        return hasPermission(menuId, "create");
    }

    public boolean canEdit(Long menuId) {
        return hasPermission(menuId, "edit");
    }

    public boolean canDelete(Long menuId) {
        return hasPermission(menuId, "delete");
    }
}
