package com.asg.hb.accounts_previous.controller;

import com.asg.hb.accounts_previous.dto.AccountLedgerDTO;
import com.asg.hb.accounts_previous.service.AccountGroupsService;
import com.asg.hb.accounts_previous.service.AccountLedgersService;
import com.asg.hb.accounts_previous.service.AccountLedgerTypesService;
import com.asg.hb.accounts_previous.service.AccountSubGroupsService;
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
@RequestMapping("/accounts/ledgers")
@RequiredArgsConstructor
public class AccountLedgersController {

    private final AccountLedgersService ledgerService;
    private final AccountLedgerTypesService ledgerTypeService;
    private final AccountGroupsService groupService;
    private final AccountSubGroupsService subGroupService;
    private final MenuPermissionService menuPermissionService;
    private final UserRepository userRepository;

    @GetMapping
    public String listLedgers(@RequestParam(defaultValue = "0") int page,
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
                .getMenuPermissionsByUrl("/accounts/ledgers", roleNames);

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

        // Get paginated ledgers
        Page<AccountLedgerDTO> ledgerPage = ledgerService.getAllAccountLedgersDTOPaginated(page, size);

        // Add permissions to model for frontend
        model.addAttribute("permissions", permissions);
        model.addAttribute("canApprove", canApprove);
        model.addAttribute("canReject", canReject);
        model.addAttribute("ledgerPage", ledgerPage);
        model.addAttribute("ledgerTypes", ledgerTypeService.getAllAccountLedgerTypesDTO());
        model.addAttribute("groups", groupService.getAllAccountGroupsDTO());
        model.addAttribute("subGroups", subGroupService.getAllAccountSubGroupsDTO());
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", ledgerPage.getTotalPages());
        model.addAttribute("totalElements", ledgerPage.getTotalElements());

        return "accounts/accountLedgersPage";
    }

    @PostMapping("/save")
    public String saveAccountLedgers(@ModelAttribute("ledger") AccountLedgerDTO ledgerDTO,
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
                .getMenuPermissionsByUrl("/accounts/ledgers", roleNames);

        try {
            if (ledgerDTO.getId() == null) {
                // Creating new ledger
                if (!permissions.get("canCreate")) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "You don't have permission to create ledgers.");
                    return "redirect:/accounts/ledgers?page=" + page + "&size=" + size;
                }
                ledgerService.createAccountLedgers(ledgerDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Ledger created successfully!");
            } else {
                // Updating existing ledger
                if (!permissions.get("canEdit")) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "You don't have permission to edit ledgers.");
                    return "redirect:/accounts/ledgers?page=" + page + "&size=" + size;
                }
                ledgerService.updateAccountLedgers(ledgerDTO.getId(), ledgerDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Ledger updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/ledgers?page=" + page + "&size=" + size;
    }

    @GetMapping("/delete/{id}")
    public String deleteAccountLedgers(@PathVariable Long id,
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
                .getMenuPermissionsByUrl("/accounts/ledgers", roleNames);

        // Check delete permission
        if (!permissions.get("canDelete")) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to delete ledgers.");
            return "redirect:/accounts/ledgers?page=" + page + "&size=" + size;
        }

        try {
            ledgerService.deleteAccountLedgers(id);
            redirectAttributes.addFlashAttribute("successMessage", "Ledger deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/ledgers?page=" + page + "&size=" + size;
    }

    @PostMapping("/approve/{id}")
    public String approveAccountLedgers(@PathVariable Long id,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int size,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        // Check if current user has approve permission
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username).orElse(null);

        if (currentUser == null || !currentUser.isCanApprove()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to approve ledgers.");
            return "redirect:/accounts/ledgers?page=" + page + "&size=" + size;
        }

        try {
            // Get current user ID from authentication
            Long userId = currentUser.getId();
            ledgerService.approveAccountLedgers(id, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Ledger approved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/ledgers?page=" + page + "&size=" + size;
    }

    @PostMapping("/reject/{id}")
    public String rejectLedger(@PathVariable Long id,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               RedirectAttributes redirectAttributes,
                               Authentication authentication) {
        // Check if current user has reject permission
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username).orElse(null);

        if (currentUser == null || !currentUser.isCanReject()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to reject ledgers.");
            return "redirect:/accounts/ledgers?page=" + page + "&size=" + size;
        }

        try {
            ledgerService.rejectAccountLedgers(id);
            redirectAttributes.addFlashAttribute("successMessage", "Ledger rejected!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/ledgers?page=" + page + "&size=" + size;
    }

    @GetMapping("/by-ledger-type/{ledgerTypeId}")
    @ResponseBody
    public List<AccountLedgerDTO> getLedgersByLedgerType(@PathVariable Long ledgerTypeId) {
        return ledgerService.getAccountLedgersByLedgerTypeId(ledgerTypeId);
    }

    @GetMapping("/by-group/{groupId}")
    @ResponseBody
    public List<AccountLedgerDTO> getLedgersByGroup(@PathVariable Long groupId) {
        return ledgerService.getAccountLedgersByGroupId(groupId);
    }

    @GetMapping("/by-sub-group/{subGroupId}")
    @ResponseBody
    public List<AccountLedgerDTO> getLedgersBySubGroup(@PathVariable Long subGroupId) {
        return ledgerService.getAccountLedgersBySubGroupId(subGroupId);
    }
}