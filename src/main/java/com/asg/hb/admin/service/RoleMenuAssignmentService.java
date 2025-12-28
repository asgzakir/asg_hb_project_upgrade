package com.asg.hb.admin.service;

import com.asg.hb.admin.dto.RoleMenuAssignmentDTO;
import com.asg.hb.admin.model.Menu;
import com.asg.hb.admin.model.MenuPermission;
import com.asg.hb.admin.model.Role;
import com.asg.hb.admin.repository.MenuPermissionRepository;
import com.asg.hb.admin.repository.MenuRepository;
import com.asg.hb.admin.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleMenuAssignmentService {

    private final MenuRepository menuRepository;
    private final RoleRepository roleRepository;
    private final MenuPermissionRepository menuPermissionRepository;

    /**
     * Get hierarchical menu structure with current permissions for a role
     */
    @Transactional(readOnly = true)
    public List<RoleMenuAssignmentDTO> getMenuHierarchyForRole(Long roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        // Get all parent menus (menus without parent)
        List<Menu> parentMenus = menuRepository.findByParentIsNullOrderByDisplayOrder();

        // Get all existing permissions for this role
        List<MenuPermission> rolePermissions = menuPermissionRepository.findByRole(role);
        Map<Long, MenuPermission> permissionMap = rolePermissions.stream()
                .collect(Collectors.toMap(mp -> mp.getMenu().getId(), mp -> mp));

        // Build hierarchy
        List<RoleMenuAssignmentDTO> hierarchy = new ArrayList<>();
        for (Menu parentMenu : parentMenus) {
            RoleMenuAssignmentDTO dto = buildMenuDTO(parentMenu, permissionMap);
            hierarchy.add(dto);
        }

        return hierarchy;
    }

    /**
     * Recursively build menu DTO with children
     */
    private RoleMenuAssignmentDTO buildMenuDTO(Menu menu, Map<Long, MenuPermission> permissionMap) {
        RoleMenuAssignmentDTO dto = new RoleMenuAssignmentDTO();
        dto.setMenuId(menu.getId());
        dto.setMenuName(menu.getName());
        dto.setMenuUrl(menu.getUrl());
        dto.setMenuIcon(menu.getIcon());
        dto.setLevel(calculateLevel(menu));

        // Set current permissions
        MenuPermission permission = permissionMap.get(menu.getId());
        if (permission != null) {
            dto.setAssigned(true);
            dto.setCanView(permission.isCanView());
            dto.setCanCreate(permission.isCanCreate());
            dto.setCanEdit(permission.isCanEdit());
            dto.setCanDelete(permission.isCanDelete());
        } else {
            dto.setAssigned(false);
            dto.setCanView(false);
            dto.setCanCreate(false);
            dto.setCanEdit(false);
            dto.setCanDelete(false);
        }

        // Get children
        List<Menu> children = menuRepository.findByParentOrderByDisplayOrder(menu);
        if (children != null && !children.isEmpty()) {
            dto.setHasChildren(true);
            List<RoleMenuAssignmentDTO> childDTOs = new ArrayList<>();
            for (Menu child : children) {
                childDTOs.add(buildMenuDTO(child, permissionMap));
            }
            dto.setChildren(childDTOs);
        } else {
            dto.setHasChildren(false);
            dto.setChildren(new ArrayList<>());
        }

        return dto;
    }

    /**
     * Calculate menu level (0 = parent, 1 = child, 2 = grandchild, etc.)
     */
    private int calculateLevel(Menu menu) {
        int level = 0;
        Menu current = menu;
        while (current.getParent() != null) {
            level++;
            current = current.getParent();
        }
        return level;
    }

    /**
     * Assign menus to a role with permissions - FIXED VERSION
     */
    @Transactional
    public void assignMenusToRole(Long roleId, List<Long> menuIds,
                                  Map<String, String> viewPermissions,
                                  Map<String, String> createPermissions,
                                  Map<String, String> editPermissions,
                                  Map<String, String> deletePermissions) {

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        // Initialize maps if null
        if (viewPermissions == null) viewPermissions = new HashMap<>();
        if (createPermissions == null) createPermissions = new HashMap<>();
        if (editPermissions == null) editPermissions = new HashMap<>();
        if (deletePermissions == null) deletePermissions = new HashMap<>();

        // Initialize menuIds if null
        if (menuIds == null) menuIds = new ArrayList<>();

        // Get all existing permissions for this role
        List<MenuPermission> existingPermissions = menuPermissionRepository.findByRole(role);

        // Delete permissions for menus that are no longer selected
        Set<Long> selectedMenuIds = new HashSet<>(menuIds);
        for (MenuPermission existing : existingPermissions) {
            if (!selectedMenuIds.contains(existing.getMenu().getId())) {
                menuPermissionRepository.delete(existing);
            }
        }

        // Create or update permissions for selected menus
        for (Long menuId : menuIds) {
            Menu menu = menuRepository.findById(menuId)
                    .orElseThrow(() -> new RuntimeException("Menu not found: " + menuId));

            boolean canView = "on".equals(viewPermissions.get(menuId.toString()));
            boolean canCreate = "on".equals(createPermissions.get(menuId.toString()));
            boolean canEdit = "on".equals(editPermissions.get(menuId.toString()));
            boolean canDelete = "on".equals(deletePermissions.get(menuId.toString()));

            MenuPermission permission = menuPermissionRepository.findByMenuAndRole(menu, role)
                    .orElse(new MenuPermission(menu, role, canView, canCreate, canEdit, canDelete));

            permission.setCanView(canView);
            permission.setCanCreate(canCreate);
            permission.setCanEdit(canEdit);
            permission.setCanDelete(canDelete);

            menuPermissionRepository.save(permission);
        }

        System.out.println("Successfully saved " + menuIds.size() + " menu assignments for role: " + role.getName());
    }

    /**
     * Assign menus to role via API (JSON format) - IMPROVED VERSION
     */
    @Transactional
    public void assignMenusToRoleApi(Long roleId, List<Map<String, Object>> assignments) {
        try {
            System.out.println("=== Service: assignMenusToRoleApi ===");
            System.out.println("Role ID: " + roleId);
            System.out.println("Assignments count: " + (assignments != null ? assignments.size() : 0));

            Role role = roleRepository.findById(roleId)
                    .orElseThrow(() -> new RuntimeException("Role not found with ID: " + roleId));

            System.out.println("Found role: " + role.getName());

            // Use custom delete query for better performance
            menuPermissionRepository.deleteByRole(role);
            menuPermissionRepository.flush();
            System.out.println("Deleted all existing permissions for role");

            // Handle empty assignments (clear all)
            if (assignments == null || assignments.isEmpty()) {
                System.out.println("No assignments provided - all permissions cleared");
                return;
            }

            // Create new permissions - batch insert
            List<MenuPermission> newPermissions = new ArrayList<>();

            for (Map<String, Object> assignment : assignments) {
                try {
                    Object menuIdObj = assignment.get("menuId");
                    if (menuIdObj == null) {
                        System.err.println("WARNING: menuId is null in assignment, skipping");
                        continue;
                    }

                    Long menuId = Long.valueOf(menuIdObj.toString());
                    boolean canView = Boolean.TRUE.equals(assignment.get("canView"));
                    boolean canCreate = Boolean.TRUE.equals(assignment.get("canCreate"));
                    boolean canEdit = Boolean.TRUE.equals(assignment.get("canEdit"));
                    boolean canDelete = Boolean.TRUE.equals(assignment.get("canDelete"));

                    Menu menu = menuRepository.findById(menuId)
                            .orElseThrow(() -> new RuntimeException("Menu not found with ID: " + menuId));

                    // Create new permission
                    MenuPermission permission = new MenuPermission(menu, role, canView, canCreate, canEdit, canDelete);
                    newPermissions.add(permission);

                } catch (Exception e) {
                    System.err.println("ERROR processing assignment: " + e.getMessage());
                    e.printStackTrace();
                    throw e;
                }
            }

            // Batch save all permissions
            if (!newPermissions.isEmpty()) {
                menuPermissionRepository.saveAll(newPermissions);
                menuPermissionRepository.flush();
                System.out.println("Successfully saved " + newPermissions.size() + " menu permissions");
            }

        } catch (Exception e) {
            System.err.println("ERROR in assignMenusToRoleApi: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to assign menus: " + e.getMessage(), e);
        }
    }

    /**
     * Copy menu assignments from one role to another
     */
    @Transactional
    public void copyMenuAssignments(Long sourceRoleId, Long targetRoleId) {
        Role sourceRole = roleRepository.findById(sourceRoleId)
                .orElseThrow(() -> new RuntimeException("Source role not found"));
        Role targetRole = roleRepository.findById(targetRoleId)
                .orElseThrow(() -> new RuntimeException("Target role not found"));

        // Get source permissions
        List<MenuPermission> sourcePermissions = menuPermissionRepository.findByRole(sourceRole);

        // Clear target permissions
        menuPermissionRepository.deleteByRole(targetRole);
        menuPermissionRepository.flush();

        // Copy permissions
        List<MenuPermission> newPermissions = new ArrayList<>();
        for (MenuPermission source : sourcePermissions) {
            MenuPermission target = new MenuPermission(
                    source.getMenu(),
                    targetRole,
                    source.isCanView(),
                    source.isCanCreate(),
                    source.isCanEdit(),
                    source.isCanDelete()
            );
            newPermissions.add(target);
        }

        menuPermissionRepository.saveAll(newPermissions);
        menuPermissionRepository.flush();
    }

    /**
     * Apply preset permission template to all menus
     */
    @Transactional
    public void applyPresetToRole(Long roleId, String preset) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        boolean canView = false, canCreate = false, canEdit = false, canDelete = false;

        switch (preset.toLowerCase()) {
            case "view_only":
                canView = true;
                break;
            case "view_create":
                canView = true;
                canCreate = true;
                break;
            case "view_edit":
                canView = true;
                canEdit = true;
                break;
            case "editor":
                canView = true;
                canCreate = true;
                canEdit = true;
                break;
            case "full_access":
                canView = true;
                canCreate = true;
                canEdit = true;
                canDelete = true;
                break;
            case "no_access":
                // All false
                break;
            default:
                throw new RuntimeException("Unknown preset: " + preset);
        }

        // Get all menus
        List<Menu> allMenus = menuRepository.findAll();

        // Clear existing permissions
        menuPermissionRepository.deleteByRole(role);
        menuPermissionRepository.flush();

        // Apply preset to all menus
        List<MenuPermission> newPermissions = new ArrayList<>();
        for (Menu menu : allMenus) {
            MenuPermission permission = new MenuPermission(menu, role, canView, canCreate, canEdit, canDelete);
            newPermissions.add(permission);
        }

        menuPermissionRepository.saveAll(newPermissions);
        menuPermissionRepository.flush();
    }

    /**
     * Clear all menu assignments for a role
     */
    @Transactional
    public void clearAllAssignments(Long roleId) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        menuPermissionRepository.deleteByRole(role);
        menuPermissionRepository.flush();
    }
}