package com.asg.hb.accounts_previous.controller;

import com.asg.hb.accounts_previous.dto.AccountLedgerTypeDTO;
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
@RequestMapping("/accounts/ledger-types")
@RequiredArgsConstructor
public class AccountLedgerTypesController {

    private final AccountLedgerTypesService ledgerTypeService;
    private final MenuPermissionService menuPermissionService;
    private final UserRepository userRepository;

    @GetMapping
    public String listLedgerTypes(@RequestParam(defaultValue = "0") int page,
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
                .getMenuPermissionsByUrl("/accounts/ledger-types", roleNames);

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

        // Get paginated ledger types
        Page<AccountLedgerTypeDTO> ledgerTypePage = ledgerTypeService.getAllAccountLedgerTypesDTOPaginated(page, size);

        // Add permissions to model for frontend
        model.addAttribute("permissions", permissions);
        model.addAttribute("canApprove", canApprove);
        model.addAttribute("canReject", canReject);
        model.addAttribute("ledgerTypePage", ledgerTypePage);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", ledgerTypePage.getTotalPages());
        model.addAttribute("totalElements", ledgerTypePage.getTotalElements());

        return "accounts/accountLedgerTypesPage";
    }

    @PostMapping("/save")
    public String saveLedgerType(@ModelAttribute("ledgerType") AccountLedgerTypeDTO ledgerTypeDTO,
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
                .getMenuPermissionsByUrl("/accounts/ledger-types", roleNames);

        try {
            if (ledgerTypeDTO.getId() == null) {
                // Creating new ledger type
                if (!permissions.get("canCreate")) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "You don't have permission to create ledger types.");
                    return "redirect:/accounts/ledger-types?page=" + page + "&size=" + size;
                }
                ledgerTypeService.createAccountLedgerTypes(ledgerTypeDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Ledger Type created successfully!");
            } else {
                // Updating existing ledger type
                if (!permissions.get("canEdit")) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "You don't have permission to edit ledger types.");
                    return "redirect:/accounts/ledger-types?page=" + page + "&size=" + size;
                }
                ledgerTypeService.updateAccountLedgerTypes(ledgerTypeDTO.getId(), ledgerTypeDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Ledger Type updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/ledger-types?page=" + page + "&size=" + size;
    }

    @GetMapping("/delete/{id}")
    public String deleteLedgerType(@PathVariable Long id,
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
                .getMenuPermissionsByUrl("/accounts/ledger-types", roleNames);

        // Check delete permission
        if (!permissions.get("canDelete")) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to delete ledger types.");
            return "redirect:/accounts/ledger-types?page=" + page + "&size=" + size;
        }

        try {
            ledgerTypeService.deleteAccountLedgerTypes(id);
            redirectAttributes.addFlashAttribute("successMessage", "Ledger Type deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/ledger-types?page=" + page + "&size=" + size;
    }
}