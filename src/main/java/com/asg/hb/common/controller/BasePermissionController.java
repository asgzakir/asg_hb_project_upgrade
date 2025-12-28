package com.asg.hb.common.controller;

import com.asg.hb.admin.service.MenuPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public abstract class BasePermissionController {

    protected final MenuPermissionService menuPermissionService;

    /**
     * Get user's role names from authentication
     */
    protected List<String> getRoleNames(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.replace("ROLE_", ""))
                .collect(Collectors.toList());
    }

    /**
     * Get permissions for a menu URL
     */
    protected Map<String, Boolean> getPermissions(String menuUrl, Authentication authentication) {
        List<String> roleNames = getRoleNames(authentication);
        return menuPermissionService.getMenuPermissionsByUrl(menuUrl, roleNames);
    }

    /**
     * Check if user has view permission
     * @return true if authorized, false if not
     */
    protected boolean checkViewPermission(String menuUrl, Authentication authentication, Model model) {
        Map<String, Boolean> permissions = getPermissions(menuUrl, authentication);

        if (!permissions.get("canView")) {
            model.addAttribute("errorMessage", "You don't have permission to view this page.");
            return false;
        }

        // Add permissions to model so frontend can use them
        model.addAttribute("permissions", permissions);
        return true;
    }

    /**
     * Check if user has create permission
     */
    protected boolean checkCreatePermission(String menuUrl, Authentication authentication,
                                            RedirectAttributes redirectAttributes, String entityName) {
        Map<String, Boolean> permissions = getPermissions(menuUrl, authentication);

        if (!permissions.get("canCreate")) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to create " + entityName + ".");
            return false;
        }
        return true;
    }

    /**
     * Check if user has edit permission
     */
    protected boolean checkEditPermission(String menuUrl, Authentication authentication,
                                          RedirectAttributes redirectAttributes, String entityName) {
        Map<String, Boolean> permissions = getPermissions(menuUrl, authentication);

        if (!permissions.get("canEdit")) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to edit " + entityName + ".");
            return false;
        }
        return true;
    }

    /**
     * Check if user has delete permission
     */
    protected boolean checkDeletePermission(String menuUrl, Authentication authentication,
                                            RedirectAttributes redirectAttributes, String entityName) {
        Map<String, Boolean> permissions = getPermissions(menuUrl, authentication);

        if (!permissions.get("canDelete")) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to delete " + entityName + ".");
            return false;
        }
        return true;
    }

    /**
     * Add pagination data to model (optional helper)
     */
    protected void addPaginationToModel(Model model, Page<?> page, int currentPage, int pageSize) {
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("totalPages", page.getTotalPages());
        model.addAttribute("totalElements", page.getTotalElements());
    }

    /**
     * Build redirect URL with pagination (optional helper)
     */
    protected String buildRedirectUrl(String baseUrl, int page, int size) {
        return String.format("redirect:%s?page=%d&size=%d", baseUrl, page, size);
    }
}