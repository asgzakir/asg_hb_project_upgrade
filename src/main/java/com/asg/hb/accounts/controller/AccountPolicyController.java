package com.asg.hb.accounts.controller;

import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.accounts.dto.AccountPolicyDTO;
import com.asg.hb.accounts.dto.ChartOfAccountsDTO;
import com.asg.hb.accounts.service.AccountPolicyService;
import com.asg.hb.accounts.service.ChartOfAccountsService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/accounts/policy")
public class AccountPolicyController extends BasePermissionController {

    private static final String MENU_URL = "/accounts/policy";
    private static final String ENTITY_NAME = "account policy";
    private static final String VIEW_NAME = "accounts/accountPolicyPage";

    private final AccountPolicyService accountPolicyService;
    private final ChartOfAccountsService chartOfAccountsService;

    public AccountPolicyController(MenuPermissionService menuPermissionService,
                                   AccountPolicyService accountPolicyService,
                                   ChartOfAccountsService chartOfAccountsService) {
        super(menuPermissionService);
        this.accountPolicyService = accountPolicyService;
        this.chartOfAccountsService = chartOfAccountsService;
    }

    @GetMapping
    public String listAccountPolicies(@RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      Model model,
                                      Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<AccountPolicyDTO> accountPolicyPage =
                accountPolicyService.getAllAccountPolicyDTOPaginated(page, size);

        // Get all Chart of Accounts with level 3 only
        List<ChartOfAccountsDTO> allChartOfAccountsDTO = chartOfAccountsService.getAllChartOfAccountsDTO()
                .stream()
                .filter(coa -> coa.getLevel() != null && coa.getLevel() == 3)
                .collect(Collectors.toList());

        model.addAttribute("accountPolicyPage", accountPolicyPage);
        model.addAttribute("allChartOfAccounts", allChartOfAccountsDTO);
        addPaginationToModel(model, accountPolicyPage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveAccountPolicy(@Valid @ModelAttribute("accountPolicy") AccountPolicyDTO dto,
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
            if (dto.getId() == null) {
                if (!checkCreatePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                // Check for duplicate voucher type on create
                if (accountPolicyService.isVoucherTypeExists(dto.getVoucherType())) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "Account Policy with voucher type '" + dto.getVoucherType() + "' already exists!");
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                accountPolicyService.createAccountPolicy(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Account Policy created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }
                accountPolicyService.updateAccountPolicy(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Account Policy updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteAccountPolicy(@PathVariable Long id,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      RedirectAttributes redirectAttributes,
                                      Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            accountPolicyService.deleteAccountPolicy(id);
            redirectAttributes.addFlashAttribute("successMessage", "Account Policy deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public AccountPolicyDTO viewAccountPolicy(@PathVariable Long id) {
        return accountPolicyService.getAccountPolicyDTOById(id);
    }
}