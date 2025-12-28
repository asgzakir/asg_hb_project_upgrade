package com.asg.hb.accounts.controller;

import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.accounts.dto.ChartOfAccountsDTO;
import com.asg.hb.accounts.service.ChartOfAccountsService;
import com.asg.hb.admin.service.MenuPermissionService;
import jakarta.validation.Valid;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/accounts/chart-of-accounts")
@EnableCaching
public class ChartOfAccountsController extends BasePermissionController {

    private static final String MENU_URL = "/accounts/chart-of-accounts";
    private static final String ENTITY_NAME = "account";
    private static final String VIEW_NAME = "accounts/chartOfAccountsPage";
    private static final String LIST_VIEW_NAME = "accounts/chartOfAccountsListPage";

    private final ChartOfAccountsService accountService;

    public ChartOfAccountsController(MenuPermissionService menuPermissionService,
                                     ChartOfAccountsService accountService) {
        super(menuPermissionService);
        this.accountService = accountService;
    }

    @GetMapping
    public String listAccounts(Model model, Authentication authentication) {
        // Check view permission
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        // Get tree structure
        List<ChartOfAccountsDTO> accountTree = accountService.getAccountTreeStructure();

        // Add attributes to model
        model.addAttribute("accountTree", accountTree);
        model.addAttribute("accountTypes", getAccountTypes());
        model.addAttribute("normalBalances", getNormalBalances());
        model.addAttribute("ledgerTypes", getLedgerTypes());

        return VIEW_NAME;
    }

    @GetMapping("/paginated")
    public String listAccountsPaginated(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "20") int size,
                                        Model model,
                                        Authentication authentication) {
        // Check view permission
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        // Get paginated accounts
        Page<ChartOfAccountsDTO> accountPage = accountService.getAllAccountsDTOPaginated(page, size);

        // Add data to model
        model.addAttribute("accountPage", accountPage);
        addPaginationToModel(model, accountPage, page, size);

        return LIST_VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveAccount(@Valid @ModelAttribute("account") ChartOfAccountsDTO accountDTO,
                              BindingResult bindingResult,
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
            redirectAttributes.addFlashAttribute("errorMessage", errorMsg.toString());
            return "redirect:" + MENU_URL;
        }

        // Preprocess: Convert empty parent_code to null
        if (accountDTO.getParentCode() != null && accountDTO.getParentCode().trim().isEmpty()) {
            accountDTO.setParentCode(null);
        }

        // Set default values if not provided
        if (accountDTO.getLedgerType() == null || accountDTO.getLedgerType().trim().isEmpty()) {
            accountDTO.setLedgerType("General Ledger");
        }
        if (accountDTO.getIsSystem() == null) {
            accountDTO.setIsSystem(false);
        }

        try {
            if (accountDTO.getId() == null) {
                // Creating new account
                if (!checkCreatePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return "redirect:" + MENU_URL;
                }
                accountService.createAccount(accountDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Account created successfully!");
            } else {
                // Updating existing account
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return "redirect:" + MENU_URL;
                }
                accountService.updateAccount(accountDTO.getId(), accountDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Account updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return "redirect:" + MENU_URL;
    }

    @GetMapping("/delete/{id}")
    public String deleteAccount(@PathVariable Long id,
                                RedirectAttributes redirectAttributes,
                                Authentication authentication) {
        // Chart of Accounts Not allow to delete 14.12.2025
        if(id != null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Warning! You are not allowed to delete the Chart of Accounts.");
            return "redirect:" + MENU_URL;
        }

        // Check delete permission
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return "redirect:" + MENU_URL;
        }

        try {
            accountService.deleteAccount(id);
            redirectAttributes.addFlashAttribute("successMessage", "Account deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return "redirect:" + MENU_URL;
    }

    @GetMapping("/toggle-status/{id}")
    public String toggleMenuStatus(@PathVariable Long id,
                                   RedirectAttributes redirectAttributes,
                                   Authentication authentication) {
        // Check edit permission for status toggle
        if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, "account status")) {
            return "redirect:" + MENU_URL;
        }

        try {
            accountService.toggleMenuStatus(id);
            redirectAttributes.addFlashAttribute("successMessage", "Account status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return "redirect:" + MENU_URL;
    }

    // ========================================
    // API ENDPOINTS FOR AJAX OPERATIONS
    // ========================================

    @GetMapping("/api/children/{parentCode}")
    @ResponseBody
    public ResponseEntity<List<ChartOfAccountsDTO>> getChildAccounts(@PathVariable String parentCode) {
        List<ChartOfAccountsDTO> children = accountService.getChildAccounts(parentCode);
        return ResponseEntity.ok(children);
    }

    @GetMapping("/api/account/{id}")
    @ResponseBody
    public ResponseEntity<ChartOfAccountsDTO> getAccount(@PathVariable Long id) {
        ChartOfAccountsDTO account = accountService.getAccountDTOById(id);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/api/generate-code")
    @ResponseBody
    public ResponseEntity<Map<String, String>> generateAccountCode(
            @RequestParam(required = false) String parentCode) {
        String generatedCode = accountService.generateAccountCode(parentCode);
        Map<String, String> response = new HashMap<>();
        response.put("accountCode", generatedCode);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/leaf-accounts")
    @ResponseBody
    public ResponseEntity<List<ChartOfAccountsDTO>> getLeafAccounts() {
        List<ChartOfAccountsDTO> leafAccounts = accountService.getLeafAccounts();
        return ResponseEntity.ok(leafAccounts);
    }

    // ========================================
    // UTILITY METHODS
    // ========================================

    private List<String> getAccountTypes() {
        return List.of(
                "Asset",
                "Liability",
                "Equity",
                "Revenue",
                "Expense"
        );
    }

    private List<String> getNormalBalances() {
        return List.of("Debit", "Credit");
    }

    private List<String> getLedgerTypes() {
        return List.of(
                "General Ledger",
                "Bank",
                "Cash"
        );
    }
}