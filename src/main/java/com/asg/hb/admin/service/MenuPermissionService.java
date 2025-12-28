package com.asg.hb.admin.service;

import com.asg.hb.admin.dto.MenuPermissionDTO;
import com.asg.hb.admin.model.Menu;
import com.asg.hb.admin.model.MenuPermission;
import com.asg.hb.admin.model.Role;
import com.asg.hb.admin.repository.MenuPermissionRepository;
import com.asg.hb.admin.repository.MenuRepository;
import com.asg.hb.admin.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuPermissionService {

    private final MenuPermissionRepository menuPermissionRepository;
    private final MenuRepository menuRepository;
    private final RoleRepository roleRepository;

    // 📹 Get all menu permissions (non-paginated - for dropdown/selection)
    @Transactional(readOnly = true)
    public List<MenuPermissionDTO> getAllPermissions() {
        return menuPermissionRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // 📹 Get all menu permissions with pagination
    @Transactional(readOnly = true)
    public Page<MenuPermissionDTO> getAllPermissionsPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<MenuPermission> permissionPage = menuPermissionRepository.findAll(pageable);
        return permissionPage.map(this::convertToDTO);
    }

    // 📹 Search permissions by menu name or role name with pagination
    @Transactional(readOnly = true)
    public Page<MenuPermissionDTO> searchPermissionsPaginated(String query, int page, int size) {
        String lowerQuery = query.toLowerCase();
        List<MenuPermissionDTO> filteredPermissions = menuPermissionRepository.findAll().stream()
                .filter(mp -> mp.getMenu().getName().toLowerCase().contains(lowerQuery)
                        || mp.getRole().getName().toLowerCase().contains(lowerQuery))
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        // Manual pagination of filtered results
        int start = page * size;
        int end = Math.min(start + size, filteredPermissions.size());

        if (start > filteredPermissions.size()) {
            start = 0;
            end = 0;
        }

        List<MenuPermissionDTO> pageContent = filteredPermissions.subList(start, end);
        return new PageImpl<>(pageContent, PageRequest.of(page, size), filteredPermissions.size());
    }

    // 📹 Bulk create or update permissions for a menu and multiple roles
    @Transactional
    public void createBulkPermissions(Long menuId, List<Long> roleIds,
                                      boolean canView, boolean canCreate,
                                      boolean canEdit, boolean canDelete) {

        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new RuntimeException("Menu not found"));

        List<Role> roles = roleRepository.findAllById(roleIds);

        for (Role role : roles) {
            MenuPermission permission = menuPermissionRepository
                    .findByMenuAndRole(menu, role)
                    .orElse(new MenuPermission(menu, role, canView, canCreate, canEdit, canDelete));

            permission.setCanView(canView);
            permission.setCanCreate(canCreate);
            permission.setCanEdit(canEdit);
            permission.setCanDelete(canDelete);

            menuPermissionRepository.save(permission);
        }
    }

    // 📹 Check permission for a menu based on multiple role IDs
    @Transactional(readOnly = true)
    public boolean hasPermission(Long menuId, List<Long> roleIds, String permissionType) {
        List<MenuPermission> permissions =
                menuPermissionRepository.findByMenuIdAndRoleIds(menuId, roleIds);

        if (permissions.isEmpty()) return false;

        MenuPermission p = permissions.get(0);
        return switch (permissionType.toLowerCase()) {
            case "view" -> p.isCanView();
            case "create" -> p.isCanCreate();
            case "edit" -> p.isCanEdit();
            case "delete" -> p.isCanDelete();
            default -> false;
        };
    }

    // 📹 Check permission using role NAMES (helper for controllers & AOP)
    @Transactional(readOnly = true)
    public boolean hasPermissionByRoleNames(Long menuId, List<String> roleNames, String permissionType) {
        List<Role> roles = roleRepository.findByNameIn(roleNames);
        List<Long> roleIds = roles.stream()
                .map(Role::getId)
                .collect(Collectors.toList());

        return hasPermission(menuId, roleIds, permissionType);
    }

    // ✅ Get all permissions for a menu URL and role names
    @Transactional(readOnly = true)
    public Map<String, Boolean> getMenuPermissionsByUrl(String menuUrl, List<String> roleNames) {
        Map<String, Boolean> permissions = new HashMap<>();
        permissions.put("canView", false);
        permissions.put("canCreate", false);
        permissions.put("canEdit", false);
        permissions.put("canDelete", false);

        Menu menu = menuRepository.findByUrl(menuUrl).orElse(null);
        if (menu == null) {
            return permissions;
        }

        List<Role> roles = roleRepository.findByNameIn(roleNames);
        List<Long> roleIds = roles.stream()
                .map(Role::getId)
                .collect(Collectors.toList());

        List<MenuPermission> menuPermissions =
                menuPermissionRepository.findByMenuIdAndRoleIds(menu.getId(), roleIds);

        if (!menuPermissions.isEmpty()) {
            // If user has multiple roles, use OR logic (if any role has permission, user has it)
            boolean canView = menuPermissions.stream().anyMatch(MenuPermission::isCanView);
            boolean canCreate = menuPermissions.stream().anyMatch(MenuPermission::isCanCreate);
            boolean canEdit = menuPermissions.stream().anyMatch(MenuPermission::isCanEdit);
            boolean canDelete = menuPermissions.stream().anyMatch(MenuPermission::isCanDelete);

            permissions.put("canView", canView);
            permissions.put("canCreate", canCreate);
            permissions.put("canEdit", canEdit);
            permissions.put("canDelete", canDelete);
        }

        return permissions;
    }

    // 📹 Delete a permission by ID
    @Transactional
    public void deletePermission(Long id) {
        menuPermissionRepository.findById(id)
                .ifPresent(menuPermissionRepository::delete);
    }

    // 📹 Search permissions by menu name or role name (non-paginated)
    @Transactional(readOnly = true)
    public List<MenuPermissionDTO> searchPermissions(String query) {
        String lowerQuery = query.toLowerCase();
        return menuPermissionRepository.findAll().stream()
                .filter(mp -> mp.getMenu().getName().toLowerCase().contains(lowerQuery)
                        || mp.getRole().getName().toLowerCase().contains(lowerQuery))
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // 📹 Convert entity → DTO
    private MenuPermissionDTO convertToDTO(MenuPermission mp) {
        MenuPermissionDTO dto = new MenuPermissionDTO();
        dto.setId(mp.getId());
        dto.setMenuId(mp.getMenu().getId());
        dto.setMenuName(mp.getMenu().getName());
        dto.setRoleId(mp.getRole().getId());
        dto.setRoleName(mp.getRole().getName());
        dto.setCanView(mp.isCanView());
        dto.setCanCreate(mp.isCanCreate());
        dto.setCanEdit(mp.isCanEdit());
        dto.setCanDelete(mp.isCanDelete());
        return dto;
    }
}