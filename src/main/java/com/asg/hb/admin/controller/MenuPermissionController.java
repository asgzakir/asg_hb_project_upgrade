package com.asg.hb.admin.controller;

import com.asg.hb.admin.dto.MenuPermissionDTO;
import com.asg.hb.admin.model.Menu;
import com.asg.hb.admin.model.Role;
import com.asg.hb.admin.repository.RoleRepository;
import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.admin.service.MenuService;
import com.asg.hb.common.controller.BasePermissionController;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/menus/menuPermissions")
public class MenuPermissionController extends BasePermissionController {

    private static final String MENU_URL = "/admin/menus/menuPermissions";
    private static final String ENTITY_NAME = "permission";
    private static final String VIEW_NAME = "admin/menuPermissions";

    private final MenuService menuService;
    private final RoleRepository roleRepository;

    public MenuPermissionController(MenuPermissionService menuPermissionService,
                                    MenuService menuService,
                                    RoleRepository roleRepository) {
        super(menuPermissionService);
        this.menuService = menuService;
        this.roleRepository = roleRepository;
    }

    @GetMapping
    public String showPermissionPage(@RequestParam(value = "query", required = false) String query,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     Model model,
                                     Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        // Get paginated permissions
        Page<MenuPermissionDTO> permissionPage;
        if (query != null && !query.trim().isEmpty()) {
            permissionPage = menuPermissionService.searchPermissionsPaginated(query.trim(), page, size);
        } else {
            permissionPage = menuPermissionService.getAllPermissionsPaginated(page, size);
        }

        List<Menu> menus = menuService.getAllMenuEntities();
        List<Role> roles = roleRepository.findAll();

        model.addAttribute("permissionPage", permissionPage);
        model.addAttribute("menus", menus);
        model.addAttribute("roles", roles);
        model.addAttribute("query", query);
        addPaginationToModel(model, permissionPage, page, size);

        return VIEW_NAME;
    }

    @GetMapping("/api")
    @ResponseBody
    public ResponseEntity<List<MenuPermissionDTO>> getAllPermissions() {
        return ResponseEntity.ok(menuPermissionService.getAllPermissions());
    }

    @PostMapping("/assign")
    public String assignPermissions(@RequestParam("menuId") Long menuId,
                                    @RequestParam("roleIds") List<Long> roleIds,
                                    @RequestParam(value = "canView", defaultValue = "false") boolean canView,
                                    @RequestParam(value = "canCreate", defaultValue = "false") boolean canCreate,
                                    @RequestParam(value = "canEdit", defaultValue = "false") boolean canEdit,
                                    @RequestParam(value = "canDelete", defaultValue = "false") boolean canDelete,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size,
                                    @RequestParam(value = "query", required = false) String query,
                                    RedirectAttributes redirectAttributes,
                                    Authentication authentication) {
        if (!checkCreatePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrlWithQuery(page, size, query);
        }

        // Validation: Menu is required
        if (menuId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Menu selection is required");
            return buildRedirectUrlWithQuery(page, size, query);
        }

        // Validation: At least one role must be selected
        if (roleIds == null || roleIds.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "At least one role must be selected");
            return buildRedirectUrlWithQuery(page, size, query);
        }

        // Validation: At least one permission must be granted
        if (!canView && !canCreate && !canEdit && !canDelete) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "At least one permission (View, Create, Edit, or Delete) must be granted");
            return buildRedirectUrlWithQuery(page, size, query);
        }

        // Business rule: If Create, Edit, or Delete is selected, View must also be selected
        if ((canCreate || canEdit || canDelete) && !canView) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "View permission is required when Create, Edit, or Delete permission is granted");
            return buildRedirectUrlWithQuery(page, size, query);
        }

        try {
            menuPermissionService.createBulkPermissions(menuId, roleIds, canView, canCreate, canEdit, canDelete);

            String message = roleIds.size() == 1
                    ? "Permission assigned successfully!"
                    : "Permissions assigned successfully to " + roleIds.size() + " roles!";

            redirectAttributes.addFlashAttribute("successMessage", message);
        } catch (Exception e) {
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.contains("duplicate") || errorMsg != null && errorMsg.contains("unique")) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Permission already exists for this menu and role combination");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Error assigning permissions: " + e.getMessage());
            }
            e.printStackTrace();
        }

        return buildRedirectUrlWithQuery(page, size, query);
    }

    @GetMapping("/delete/{id}")
    public String deletePermission(@PathVariable Long id,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(value = "query", required = false) String query,
                                   RedirectAttributes redirectAttributes,
                                   Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrlWithQuery(page, size, query);
        }

        try {
            menuPermissionService.deletePermission(id);
            redirectAttributes.addFlashAttribute("successMessage", "Permission deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting permission: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrlWithQuery(page, size, query);
    }

    /**
     * Helper method to build redirect URL with query parameter support
     */
    private String buildRedirectUrlWithQuery(int page, int size, String query) {
        StringBuilder url = new StringBuilder(MENU_URL)
                .append("?page=").append(page)
                .append("&size=").append(size);
        if (query != null && !query.trim().isEmpty()) {
            url.append("&query=").append(query);
        }
        return "redirect:" + url;
    }
}