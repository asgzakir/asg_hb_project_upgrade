package com.asg.hb.accounts_previous.controller;

import com.asg.hb.accounts_previous.dto.AccountSubGroupDTO;
import com.asg.hb.accounts_previous.service.AccountSubGroupsService;
import com.asg.hb.accounts_previous.service.AccountLedgerTypesService;
import com.asg.hb.accounts_previous.service.AccountGroupsService;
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
@RequestMapping("/accounts/account-sub-groups")
@RequiredArgsConstructor
public class AccountSubGroupsController {

    private final AccountSubGroupsService accountSubGroupsService;
    private final AccountLedgerTypesService ledgerTypeService;
    private final AccountGroupsService accountGroupsService;
    private final MenuPermissionService menuPermissionService;
    private final UserRepository userRepository;

    @GetMapping
    public String listAccountSubGroups(@RequestParam(defaultValue = "0") int page,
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
                .getMenuPermissionsByUrl("/accounts/account-sub-groups", roleNames);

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

        // Get paginated account sub groups
        Page<AccountSubGroupDTO> accountSubGroupPage = accountSubGroupsService.getAllAccountSubGroupsDTOPaginated(page, size);

        // Add permissions to model for frontend
        model.addAttribute("permissions", permissions);
        model.addAttribute("canApprove", canApprove);
        model.addAttribute("canReject", canReject);
        model.addAttribute("accountSubGroupPage", accountSubGroupPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", accountSubGroupPage.getTotalPages());
        model.addAttribute("totalElements", accountSubGroupPage.getTotalElements());
        model.addAttribute("ledgerTypes", ledgerTypeService.getAllAccountLedgerTypesDTO());
        model.addAttribute("groups", accountGroupsService.getAllAccountGroupsDTO());

        return "accounts/accountSubGroupsPage";
    }

    @PostMapping("/save")
    public String saveAccountSubGroup(@ModelAttribute("accountSubGroup") AccountSubGroupDTO accountSubGroupDTO,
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
                .getMenuPermissionsByUrl("/accounts/account-sub-groups", roleNames);

        try {
            if (accountSubGroupDTO.getId() == null) {
                // Creating new account sub group
                if (!permissions.get("canCreate")) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "You don't have permission to create account sub groups.");
                    return "redirect:/accounts/account-sub-groups?page=" + page + "&size=" + size;
                }
                accountSubGroupsService.createAccountSubGroups(accountSubGroupDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Account Sub Group created successfully!");
            } else {
                // Updating existing account sub group
                if (!permissions.get("canEdit")) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "You don't have permission to edit account sub groups.");
                    return "redirect:/accounts/account-sub-groups?page=" + page + "&size=" + size;
                }
                accountSubGroupsService.updateAccountSubGroups(accountSubGroupDTO.getId(), accountSubGroupDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Account Sub Group updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/account-sub-groups?page=" + page + "&size=" + size;
    }

    @GetMapping("/delete/{id}")
    public String deleteAccountSubGroup(@PathVariable Long id,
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
                .getMenuPermissionsByUrl("/accounts/account-sub-groups", roleNames);

        // Check delete permission
        if (!permissions.get("canDelete")) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to delete account sub groups.");
            return "redirect:/accounts/account-sub-groups?page=" + page + "&size=" + size;
        }

        try {
            accountSubGroupsService.deleteAccountSubGroup(id);
            redirectAttributes.addFlashAttribute("successMessage", "Account Sub Group deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/account-sub-groups?page=" + page + "&size=" + size;
    }

    @PostMapping("/approve/{id}")
    public String approveAccountSubGroup(@PathVariable Long id,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "10") int size,
                                         Authentication authentication,
                                         RedirectAttributes redirectAttributes) {
        // Check if current user has approve permission
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username).orElse(null);

        if (currentUser == null || !currentUser.isCanApprove()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to approve account sub groups.");
            return "redirect:/accounts/account-sub-groups?page=" + page + "&size=" + size;
        }

        try {
            // Get current user ID from authentication
            Long userId = currentUser.getId();
            accountSubGroupsService.approveAccountSubGroups(id, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Account Sub Group approved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/account-sub-groups?page=" + page + "&size=" + size;
    }

    @PostMapping("/reject/{id}")
    public String rejectAccountSubGroup(@PathVariable Long id,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        RedirectAttributes redirectAttributes,
                                        Authentication authentication) {
        // Check if current user has reject permission
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username).orElse(null);

        if (currentUser == null || !currentUser.isCanReject()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to reject account sub groups.");
            return "redirect:/accounts/account-sub-groups?page=" + page + "&size=" + size;
        }

        try {
            accountSubGroupsService.rejectAccountSubGroups(id);
            redirectAttributes.addFlashAttribute("successMessage", "Account Sub Group rejected!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/account-sub-groups?page=" + page + "&size=" + size;
    }

    @GetMapping("/by-ledger-type/{ledgerTypeId}")
    @ResponseBody
    public List<AccountSubGroupDTO> getAccountSubGroupsByLedgerType(@PathVariable Long ledgerTypeId) {
        return accountSubGroupsService.getAccountSubGroupsByLedgerTypeId(ledgerTypeId);
    }

    @GetMapping("/by-group/{groupId}")
    @ResponseBody
    public List<AccountSubGroupDTO> getAccountSubGroupsByGroup(@PathVariable Long groupId) {
        return accountSubGroupsService.getAccountSubGroupsByGroupId(groupId);
    }
}