package com.asg.hb.accounts.controller;

import com.asg.hb.accounts.dto.AccountOpeningBalanceDTO;
import com.asg.hb.accounts.service.AccountOpeningBalanceService;
import com.asg.hb.accounts.service.ChartOfAccountsService;
import com.asg.hb.accounts.service.AccountStakeholdersService;
import com.asg.hb.accounts.service.AccountCostCenterService;
import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.common.enums.PartyType;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/accounts/account_opening_balances")
public class AccountOpeningBalanceController extends BasePermissionController {

    private static final String MENU_URL = "/accounts/account_opening_balances";
    private static final String ENTITY_NAME = "account opening balance";
    private static final String VIEW_NAME = "accounts/accountOpeningBalancePage";

    private final AccountOpeningBalanceService accountOpeningBalanceService;
    private final ChartOfAccountsService chartOfAccountsService;
    private final AccountStakeholdersService accountStakeholdersService;
    private final AccountCostCenterService accountCostCenterService;

    public AccountOpeningBalanceController(MenuPermissionService menuPermissionService,
                                           AccountOpeningBalanceService accountOpeningBalanceService,
                                           ChartOfAccountsService chartOfAccountsService,
                                           AccountStakeholdersService accountStakeholdersService,
                                           AccountCostCenterService accountCostCenterService) {
        super(menuPermissionService);
        this.accountOpeningBalanceService = accountOpeningBalanceService;
        this.chartOfAccountsService = chartOfAccountsService;
        this.accountStakeholdersService = accountStakeholdersService;
        this.accountCostCenterService = accountCostCenterService;
    }

    @GetMapping
    public String listAccountOpeningBalances(@RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             Model model,
                                             Authentication authentication) {
        // Check view permission
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        // Get paginated data
        Page<AccountOpeningBalanceDTO> accountOpeningBalancePage =
                accountOpeningBalanceService.getAllAccountOpeningBalancesDTOPaginated(page, size);

        // Add data to model
        model.addAttribute("accountOpeningBalancePage", accountOpeningBalancePage);
        addPaginationToModel(model, accountOpeningBalancePage, page, size);

        // Add dropdown data - Only Level 4 accounts for Chart of Accounts
        model.addAttribute("chartOfAccounts", chartOfAccountsService.getAccountsByLevel(4));
        model.addAttribute("stakeholders", accountStakeholdersService.getAllAccountStakeholdersDTO());
        model.addAttribute("costCenters", accountCostCenterService.getAllAccountCostCentersDTO());
        model.addAttribute("partyTypes", PartyType.values());

        model.addAttribute("fiscalYears", generateFiscalYears());

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveAccountOpeningBalance(@Valid @ModelAttribute("accountOpeningBalance") AccountOpeningBalanceDTO accountOpeningBalanceDTO,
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
            redirectAttributes.addFlashAttribute("errorMessage", errorMsg.toString());
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            accountOpeningBalanceDTO.validateBusinessRules();

            if (accountOpeningBalanceDTO.getId() == null) {
                // Creating new opening balance
                if (!checkCreatePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }
                accountOpeningBalanceService.createAccountOpeningBalance(accountOpeningBalanceDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Account opening balance created successfully!");
            } else {
                // Updating existing opening balance
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }
                accountOpeningBalanceService.updateAccountOpeningBalance(accountOpeningBalanceDTO.getId(), accountOpeningBalanceDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Account opening balance updated successfully!");
            }
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Validation Error: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteAccountOpeningBalance(@PathVariable Long id,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              RedirectAttributes redirectAttributes,
                                              Authentication authentication) {
        // Check delete permission
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            accountOpeningBalanceService.deleteAccountOpeningBalance(id);
            redirectAttributes.addFlashAttribute("successMessage", "Account opening balance deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public AccountOpeningBalanceDTO viewAccountOpeningBalance(@PathVariable Long id) {
        return accountOpeningBalanceService.getAccountOpeningBalanceDTOById(id);
    }

    /**
     * Generate fiscal year options (current year - 5 to current year + 5)
     */
    private List<Integer> generateFiscalYears() {
        int currentYear = Year.now().getValue();
        List<Integer> years = new ArrayList<>();
        for (int i = currentYear - 5; i <= currentYear + 5; i++) {
            years.add(i);
        }
        return years;
    }
}