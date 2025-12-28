package com.asg.hb.accounts.controller;

import com.asg.hb.accounts.dto.AccountCostCenterDTO;
import com.asg.hb.accounts.service.AccountCostCenterService;
import com.asg.hb.admin.service.MenuPermissionService;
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
@RequestMapping("/accounts/account_cost_center")
public class AccountCostCenterController extends BasePermissionController {

    private static final String MENU_URL = "/accounts/account_cost_center";
    private static final String ENTITY_NAME = "cost center";
    private static final String VIEW_NAME = "accounts/accountCostCenterPage";

    private final AccountCostCenterService accountCostCenterService;

    public AccountCostCenterController(MenuPermissionService menuPermissionService,
                                       AccountCostCenterService accountCostCenterService) {
        super(menuPermissionService);
        this.accountCostCenterService = accountCostCenterService;
    }

    @GetMapping
    public String listAccountCostCenter(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        Model model,
                                        Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<AccountCostCenterDTO> accountCostCenterPage =
                accountCostCenterService.getAllAccountCostCenterDTOPaginated(page, size);

        model.addAttribute("accountCostCenterPage", accountCostCenterPage);
        addPaginationToModel(model, accountCostCenterPage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveAccountCostCenter(@Valid @ModelAttribute("accountCostCenter") AccountCostCenterDTO dto,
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
                // Creating new AccountCostCenter
                if (!checkCreatePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }
                accountCostCenterService.createAccountCostCenter(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Cost Center created successfully!");
            } else {
                // Updating existing AccountCostCenter
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }
                accountCostCenterService.updateAccountCostCenter(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Cost Center updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteAccountCostCenter(@PathVariable Long id,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "10") int size,
                                          RedirectAttributes redirectAttributes,
                                          Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            accountCostCenterService.deleteAccountCostCenter(id);
            redirectAttributes.addFlashAttribute("successMessage", "Cost Center deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public AccountCostCenterDTO viewAccountCostCenter(@PathVariable Long id) {
        return accountCostCenterService.getAccountCostCenterDTOById(id);
    }
}