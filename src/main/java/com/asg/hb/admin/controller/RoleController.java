package com.asg.hb.admin.controller;

import com.asg.hb.admin.dto.RoleDTO;
import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.admin.service.RoleService;
import com.asg.hb.common.controller.BasePermissionController;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/roles")
public class RoleController extends BasePermissionController {

    private static final String MENU_URL = "/admin/roles";
    private static final String ENTITY_NAME = "role";
    private static final String VIEW_NAME = "admin/roleIndex";

    private final RoleService roleService;

    public RoleController(MenuPermissionService menuPermissionService,
                          RoleService roleService) {
        super(menuPermissionService);
        this.roleService = roleService;
    }

    @GetMapping
    public String listRoles(@RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "10") int size,
                            Model model,
                            Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<RoleDTO> rolePage = roleService.getAllRolesDTOPaginated(page, size);

        model.addAttribute("rolePage", rolePage);
        addPaginationToModel(model, rolePage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveRole(@Valid @ModelAttribute RoleDTO roleDTO,
                           BindingResult bindingResult,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size,
                           RedirectAttributes redirectAttributes,
                           Authentication authentication) {

        // Check for validation errors
        if (bindingResult.hasErrors()) {
            StringBuilder errorMsg = new StringBuilder("Validation errors: ");
            bindingResult.getFieldErrors().forEach(error ->
                    errorMsg.append(error.getField())
                            .append(" - ")
                            .append(error.getDefaultMessage())
                            .append("; ")
            );
            bindingResult.getGlobalErrors().forEach(error ->
                    errorMsg.append(error.getDefaultMessage()).append("; ")
            );
            redirectAttributes.addFlashAttribute("errorMessage", errorMsg.toString());
            return buildRedirectUrl(MENU_URL, page, size);
        }

        // Additional validation: Normalize role name
        if (roleDTO.getName() != null) {
            roleDTO.setName(roleDTO.getName().trim().toUpperCase());
        }

        // Additional validation: Clean description
        if (roleDTO.getDescription() != null) {
            roleDTO.setDescription(roleDTO.getDescription().trim());
        }

        try {
            if (roleDTO.getId() == null) {
                if (!checkCreatePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                roleService.createRole(roleDTO);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Role '" + roleDTO.getName() + "' created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                roleService.updateRole(roleDTO.getId(), roleDTO);
                redirectAttributes.addFlashAttribute("successMessage",
                        "Role '" + roleDTO.getName() + "' updated successfully!");
            }
        } catch (Exception e) {
            String errorMsg = e.getMessage();
            if (errorMsg != null && (errorMsg.contains("duplicate") || errorMsg.contains("unique") || errorMsg.contains("already exists"))) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Role name '" + roleDTO.getName() + "' already exists. Please choose a different name.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            }
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteRole(@PathVariable Long id,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             RedirectAttributes redirectAttributes,
                             Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            // Check if role is in use before deletion
            roleService.deleteRole(id);
            redirectAttributes.addFlashAttribute("successMessage", "Role deleted successfully!");
        } catch (Exception e) {
            String errorMsg = e.getMessage();
            if (errorMsg != null && (errorMsg.contains("foreign key") || errorMsg.contains("constraint") || errorMsg.contains("in use"))) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Cannot delete role as it is currently assigned to users or has permissions. Please remove all assignments first.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            }
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public RoleDTO viewRole(@PathVariable Long id) {
        return roleService.getRoleDTOById(id);
    }
}