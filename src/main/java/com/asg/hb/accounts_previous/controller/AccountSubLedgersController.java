package com.asg.hb.accounts_previous.controller;

import com.asg.hb.accounts_previous.dto.AccountSubLedgerDTO;
import com.asg.hb.accounts_previous.service.*;
import com.asg.hb.admin.model.User;
import com.asg.hb.admin.repository.UserRepository;
import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.accounts.service.AccountStakeholdersService;
import com.asg.hb.sales.service.SetupAreasService;
import com.asg.hb.sales.service.SetupDivisionsService;
import com.asg.hb.sales.service.SetupMarketsService;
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
@RequestMapping("/accounts/sub-ledgers")
@RequiredArgsConstructor
public class AccountSubLedgersController {

    private final AccountSubLedgersService subLedgerService;
    private final AccountLedgerTypesService ledgerTypeService;
    private final AccountGlTypesService glTypeService;
    private final AccountGroupsService groupService;
    private final AccountSubGroupsService subGroupService;
    private final AccountLedgersService ledgerService;
    private final AccountStakeholdersService customerService;
    private final SetupDivisionsService divisionService;
    private final SetupAreasService areaService;
    private final SetupMarketsService marketService;
    private final MenuPermissionService menuPermissionService;
    private final UserRepository userRepository;

    @GetMapping
    public String listSubLedgers(@RequestParam(defaultValue = "0") int page,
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
                .getMenuPermissionsByUrl("/accounts/sub-ledgers", roleNames);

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

        // Get paginated sub ledgers
        Page<AccountSubLedgerDTO> subLedgerPage = subLedgerService.getAllAccountSubLedgersDTOPaginated(page, size);

        // Add permissions to model for frontend
        model.addAttribute("permissions", permissions);
        model.addAttribute("canApprove", canApprove);
        model.addAttribute("canReject", canReject);
        model.addAttribute("subLedgerPage", subLedgerPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", subLedgerPage.getTotalPages());
        model.addAttribute("totalElements", subLedgerPage.getTotalElements());

        // Load dropdown data
        model.addAttribute("ledgerTypes", ledgerTypeService.getAllAccountLedgerTypesDTO());
        model.addAttribute("glTypes", glTypeService.getAllAccountGlTypesDTO());
        model.addAttribute("groups", groupService.getAllAccountGroupsDTO());
        model.addAttribute("subGroups", subGroupService.getAllAccountSubGroupsDTO());
        model.addAttribute("ledgers", ledgerService.getAllAccountLedgersDTO());
        model.addAttribute("customers", customerService.getAllAccountStakeholdersDTO());
        model.addAttribute("divisions", divisionService.getAllSetupDivisionsDTO());
        model.addAttribute("areas", areaService.getAllSetupAreasDTO());
        model.addAttribute("markets", marketService.getAllSetupMarketsDTO());

        return "accounts/accountSubLedgersPage";
    }

    @PostMapping("/save")
    public String saveSubLedger(@ModelAttribute("subLedger") AccountSubLedgerDTO subLedgerDTO,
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
                .getMenuPermissionsByUrl("/accounts/sub-ledgers", roleNames);

        try {
            if (subLedgerDTO.getId() == null) {
                // Creating new sub ledger
                if (!permissions.get("canCreate")) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "You don't have permission to create sub ledgers.");
                    return "redirect:/accounts/sub-ledgers?page=" + page + "&size=" + size;
                }
                subLedgerService.createAccountSubLedgers(subLedgerDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Sub Ledger created successfully!");
            } else {
                // Updating existing sub ledger
                if (!permissions.get("canEdit")) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "You don't have permission to edit sub ledgers.");
                    return "redirect:/accounts/sub-ledgers?page=" + page + "&size=" + size;
                }
                subLedgerService.updateAccountSubLedgers(subLedgerDTO.getId(), subLedgerDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Sub Ledger updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/sub-ledgers?page=" + page + "&size=" + size;
    }

    @GetMapping("/delete/{id}")
    public String deleteSubLedger(@PathVariable Long id,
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
                .getMenuPermissionsByUrl("/accounts/sub-ledgers", roleNames);

        // Check delete permission
        if (!permissions.get("canDelete")) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to delete sub ledgers.");
            return "redirect:/accounts/sub-ledgers?page=" + page + "&size=" + size;
        }

        try {
            subLedgerService.deleteAccountSubLedgers(id);
            redirectAttributes.addFlashAttribute("successMessage", "Sub Ledger deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/sub-ledgers?page=" + page + "&size=" + size;
    }

    @PostMapping("/approve/{id}")
    public String approveSubLedger(@PathVariable Long id,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        // Check if current user has approve permission
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username).orElse(null);

        if (currentUser == null || !currentUser.isCanApprove()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to approve sub ledgers.");
            return "redirect:/accounts/sub-ledgers?page=" + page + "&size=" + size;
        }

        try {
            // Get current user ID from authentication
            Long userId = currentUser.getId();
            subLedgerService.approveAccountSubLedgers(id, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Sub Ledger approved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/sub-ledgers?page=" + page + "&size=" + size;
    }

    @PostMapping("/reject/{id}")
    public String rejectSubLedger(@PathVariable Long id,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  RedirectAttributes redirectAttributes,
                                  Authentication authentication) {
        // Check if current user has reject permission
        String username = authentication.getName();
        User currentUser = userRepository.findByUsername(username).orElse(null);

        if (currentUser == null || !currentUser.isCanReject()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to reject sub ledgers.");
            return "redirect:/accounts/sub-ledgers?page=" + page + "&size=" + size;
        }

        try {
            subLedgerService.rejectAccountSubLedgers(id);
            redirectAttributes.addFlashAttribute("successMessage", "Sub Ledger rejected!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/accounts/sub-ledgers?page=" + page + "&size=" + size;
    }

    @GetMapping("/by-ledger-type/{ledgerTypeId}")
    @ResponseBody
    public List<AccountSubLedgerDTO> getSubLedgersByLedgerType(@PathVariable Long ledgerTypeId) {
        return subLedgerService.getAccountSubLedgersByLedgerTypeId(ledgerTypeId);
    }

    @GetMapping("/by-gl-type/{glTypeId}")
    @ResponseBody
    public List<AccountSubLedgerDTO> getSubLedgersByGlType(@PathVariable Long glTypeId) {
        return subLedgerService.getAccountSubLedgersByGlTypeId(glTypeId);
    }

    @GetMapping("/by-group/{groupId}")
    @ResponseBody
    public List<AccountSubLedgerDTO> getSubLedgersByGroup(@PathVariable Long groupId) {
        return subLedgerService.getAccountSubLedgersByGroupId(groupId);
    }

    @GetMapping("/by-sub-group/{subGroupId}")
    @ResponseBody
    public List<AccountSubLedgerDTO> getSubLedgersBySubGroup(@PathVariable Long subGroupId) {
        return subLedgerService.getAccountSubLedgersBySubGroupId(subGroupId);
    }

    @GetMapping("/by-ledger/{ledgerId}")
    @ResponseBody
    public List<AccountSubLedgerDTO> getSubLedgersByLedger(@PathVariable Long ledgerId) {
        return subLedgerService.getAccountSubLedgersByLedgerId(ledgerId);
    }

    @GetMapping("/by-customer/{customerId}")
    @ResponseBody
    public List<AccountSubLedgerDTO> getSubLedgersByCustomer(@PathVariable Long customerId) {
        return subLedgerService.getAccountSubLedgersByCustomerId(customerId);
    }

    @GetMapping("/by-division/{divisionId}")
    @ResponseBody
    public List<AccountSubLedgerDTO> getSubLedgersByDivision(@PathVariable Long divisionId) {
        return subLedgerService.getAccountSubLedgersByDivisionId(divisionId);
    }

    @GetMapping("/by-area/{areaId}")
    @ResponseBody
    public List<AccountSubLedgerDTO> getSubLedgersByArea(@PathVariable Long areaId) {
        return subLedgerService.getAccountSubLedgersByAreaId(areaId);
    }

    @GetMapping("/by-market/{marketId}")
    @ResponseBody
    public List<AccountSubLedgerDTO> getSubLedgersByMarket(@PathVariable Long marketId) {
        return subLedgerService.getAccountSubLedgersByMarketId(marketId);
    }
}