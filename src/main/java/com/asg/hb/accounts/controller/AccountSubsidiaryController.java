package com.asg.hb.accounts.controller;

import com.asg.hb.accounts.dto.AccountSubsidiaryDTO;
import com.asg.hb.accounts.service.AccountSubsidiaryService;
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
@RequestMapping("/accounts/account_subsidiary")
public class AccountSubsidiaryController extends BasePermissionController {

    private static final String MENU_URL = "/accounts/account_subsidiary";
    private static final String ENTITY_NAME = "account subsidiary";
    private static final String VIEW_NAME = "accounts/accountSubsidiaryPage";

    private final AccountSubsidiaryService accountSubsidiaryService;

    public AccountSubsidiaryController(MenuPermissionService menuPermissionService,
                                       AccountSubsidiaryService accountSubsidiaryService) {
        super(menuPermissionService);
        this.accountSubsidiaryService = accountSubsidiaryService;
    }

    @GetMapping
    public String listAccountSubsidiary(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        Model model,
                                        Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<AccountSubsidiaryDTO> accountSubsidiaryPage =
                accountSubsidiaryService.getAllAccountSubsidiaryDTOPaginated(page, size);

        model.addAttribute("accountSubsidiaryPage", accountSubsidiaryPage);
        addPaginationToModel(model, accountSubsidiaryPage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveAccountSubsidiary(@Valid @ModelAttribute("accountSubsidiary") AccountSubsidiaryDTO dto,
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

                accountSubsidiaryService.createAccountSubsidiary(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Account Subsidiary created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                accountSubsidiaryService.updateAccountSubsidiary(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Account Subsidiary updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteAccountSubsidiary(@PathVariable Long id,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "10") int size,
                                          RedirectAttributes redirectAttributes,
                                          Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            accountSubsidiaryService.deleteAccountSubsidiary(id);
            redirectAttributes.addFlashAttribute("successMessage", "Account Subsidiary deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public AccountSubsidiaryDTO viewAccountSubsidiary(@PathVariable Long id) {
        return accountSubsidiaryService.getAccountSubsidiaryDTOById(id);
    }
}