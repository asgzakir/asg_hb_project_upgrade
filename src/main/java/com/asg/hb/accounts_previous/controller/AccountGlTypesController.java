package com.asg.hb.accounts_previous.controller;

import com.asg.hb.accounts_previous.dto.AccountGlTypeDTO;
import com.asg.hb.accounts_previous.service.AccountGlTypesService;
import com.asg.hb.admin.service.MenuPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/accounts/gl-types")
@RequiredArgsConstructor
public class AccountGlTypesController {

    private final AccountGlTypesService glTypeService;
    private final MenuPermissionService menuPermissionService;

    @GetMapping
    public String listAccountGlTypes(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              Model model,
                              Authentication authentication) {
        // Get user's role names
        List<String> roleNames = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.replace("ROLE_", "")) // Remove ROLE_ prefix
                .collect(Collectors.toList());

        // Get permissions for this menu
        Map<String, Boolean> permissions = menuPermissionService
                .getMenuPermissionsByUrl("/accounts/gl-types", roleNames);

        // Check if user has view permission
        if (!permissions.get("canView")) {
            model.addAttribute("errorMessage", "You don't have permission to view this page.");
            return "error/403"; // Return forbidden page
        }

        // Get paginated GL types
        Page<AccountGlTypeDTO> glTypePage = glTypeService.getAllAccountGlTypesDTOPaginated(page, size);

        // Add permissions to model for frontend
        model.addAttribute("permissions", permissions);
        model.addAttribute("glTypePage", glTypePage);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", glTypePage.getTotalPages());
        model.addAttribute("totalElements", glTypePage.getTotalElements());

        return "accounts/accountGlTypesPage";
    }

    @PostMapping("/save")
    public String saveAccountGlTypes(@ModelAttribute("glType") AccountGlTypeDTO glTypeDTO,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             RedirectAttributes redirectAttributes,
                             Authentication authentication) {
        // Get user's role names
        List<String> roleNames = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.replace("ROLE_", ""))
                .collect(Collectors.toList());

        // Get permissions
        Map<String, Boolean> permissions = menuPermissionService
                .getMenuPermissionsByUrl("/accounts/gl-types", roleNames);

        try {
            if (glTypeDTO.getId() == null) {
                // Creating new GL type
                if (!permissions.get("canCreate")) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "You don't have permission to create GL types.");
                    return "redirect:/accounts/gl-types?page=" + page + "&size=" + size;
                }
                glTypeService.createAccountGlTypes(glTypeDTO);
                redirectAttributes.addFlashAttribute("successMessage", "GL Type created successfully!");
            } else {
                // Updating existing GL type
                if (!permissions.get("canEdit")) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "You don't have permission to edit GL types.");
                    return "redirect:/accounts/gl-types?page=" + page + "&size=" + size;
                }
                glTypeService.updateAccountGlTypes(glTypeDTO.getId(), glTypeDTO);
                redirectAttributes.addFlashAttribute("successMessage", "GL Type updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/gl-types?page=" + page + "&size=" + size;
    }

    @GetMapping("/delete/{id}")
    public String deleteAccountGlTypes(@PathVariable Long id,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               RedirectAttributes redirectAttributes,
                               Authentication authentication) {
        // Get user's role names
        List<String> roleNames = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.replace("ROLE_", ""))
                .collect(Collectors.toList());

        // Get permissions
        Map<String, Boolean> permissions = menuPermissionService
                .getMenuPermissionsByUrl("/accounts/gl-types", roleNames);

        // Check delete permission
        if (!permissions.get("canDelete")) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to delete GL types.");
            return "redirect:/accounts/gl-types?page=" + page + "&size=" + size;
        }

        try {
            glTypeService.deleteAccountGlTypes(id);
            redirectAttributes.addFlashAttribute("successMessage", "GL Type deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/gl-types?page=" + page + "&size=" + size;
    }
}