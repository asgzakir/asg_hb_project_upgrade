package com.asg.hb.accounts_previous.controller;

import com.asg.hb.accounts_previous.dto.AccountGroupDTO;
import com.asg.hb.accounts_previous.service.AccountGroupsService;
import com.asg.hb.accounts_previous.service.AccountLedgerTypesService;
import com.asg.hb.admin.model.User;
import com.asg.hb.admin.repository.UserRepository;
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
@RequestMapping("/accounts/account-groups")
@RequiredArgsConstructor
public class AccountGroupsController {

    private final AccountGroupsService accountGroupsService;
    private final AccountLedgerTypesService ledgerTypeService;
    private final MenuPermissionService menuPermissionService;
    private final UserRepository userRepository;

    @GetMapping
    public String listAccountGroups(@RequestParam(defaultValue = "0") int page,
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
                .getMenuPermissionsByUrl("/accounts/account-groups", roleNames);

        // Check if user has view permission
        if (!permissions.get("canView")) {
            model.addAttribute("errorMessage", "You don't have permission to view this page.");
            return "error/403"; // Return forbidden page
        }

        // Get current user's approve/reject permissions
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username).orElse(null);
        boolean canApprove = currentUser != null && currentUser.isCanApprove();
        boolean canReject = currentUser != null && currentUser.isCanReject();

        // Get paginated account groups
        Page<AccountGroupDTO> accountGroupPage = accountGroupsService.getAllAccountGroupsDTOPaginated(page, size);

        // Add permissions to model for frontend
        model.addAttribute("permissions", permissions);
        model.addAttribute("canApprove", canApprove);
        model.addAttribute("canReject", canReject);
        model.addAttribute("accountGroupPage", accountGroupPage);
        model.addAttribute("ledgerTypes", ledgerTypeService.getAllAccountLedgerTypesDTO());
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", accountGroupPage.getTotalPages());
        model.addAttribute("totalElements", accountGroupPage.getTotalElements());

        return "accounts/accountGroupsPage";
    }

    @PostMapping("/save")
    public String saveAccountGroups(@ModelAttribute("accountGroup") AccountGroupDTO accountGroupDTO,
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
                .getMenuPermissionsByUrl("/accounts/account-groups", roleNames);

        try {
            if (accountGroupDTO.getId() == null) {
                // Creating new account group
                if (!permissions.get("canCreate")) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "You don't have permission to create account groups.");
                    return "redirect:/accounts/account-groups?page=" + page + "&size=" + size;
                }
                accountGroupsService.createAccountGroups(accountGroupDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Account Group created successfully!");
            } else {
                // Updating existing account group
                if (!permissions.get("canEdit")) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "You don't have permission to edit account groups.");
                    return "redirect:/accounts/account-groups?page=" + page + "&size=" + size;
                }
                accountGroupsService.updateAccountGroups(accountGroupDTO.getId(), accountGroupDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Account Group updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/account-groups?page=" + page + "&size=" + size;
    }

    @GetMapping("/delete/{id}")
    public String deleteAccountGroups(@PathVariable Long id,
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
                .getMenuPermissionsByUrl("/accounts/account-groups", roleNames);

        // Check delete permission
        if (!permissions.get("canDelete")) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to delete account groups.");
            return "redirect:/accounts/account-groups?page=" + page + "&size=" + size;
        }

        try {
            accountGroupsService.deleteAccountGroups(id);
            redirectAttributes.addFlashAttribute("successMessage", "Account Group deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/account-groups?page=" + page + "&size=" + size;
    }

    @PostMapping("/approve/{id}")
    public String approveAccountGroups(@PathVariable Long id,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      Authentication authentication,
                                      RedirectAttributes redirectAttributes) {
        // Check if current user has approve permission
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username).orElse(null);

        if (currentUser == null || !currentUser.isCanApprove()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to approve account groups.");
            return "redirect:/accounts/account-groups?page=" + page + "&size=" + size;
        }

        try {
            // Get current user ID from authentication
            Long userId = currentUser.getId();
            accountGroupsService.approveAccountGroups(id, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Account Group approved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/account-groups?page=" + page + "&size=" + size;
    }

    @PostMapping("/reject/{id}")
    public String rejectAccountGroups(@PathVariable Long id,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     RedirectAttributes redirectAttributes,
                                     Authentication authentication) {
        // Check if current user has reject permission
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username).orElse(null);

        if (currentUser == null || !currentUser.isCanReject()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to reject account groups.");
            return "redirect:/accounts/account-groups?page=" + page + "&size=" + size;
        }

        try {
            accountGroupsService.rejectAccountGroups(id);
            redirectAttributes.addFlashAttribute("successMessage", "Account Group rejected!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/account-groups?page=" + page + "&size=" + size;
    }
}