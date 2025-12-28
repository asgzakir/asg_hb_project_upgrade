package com.asg.hb.accounts.controller;

import com.asg.hb.accounts.dto.AccountPeriodDTO;
import com.asg.hb.accounts.service.AccountPeriodService;
import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.common.enums.PeriodNumber;
import com.asg.hb.common.enums.PeriodStatus;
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
@RequestMapping("/accounts/account_periods")
public class AccountPeriodController extends BasePermissionController {

    private static final String MENU_URL = "/accounts/account_periods";
    private static final String ENTITY_NAME = "account period";
    private static final String VIEW_NAME = "accounts/accountPeriodPage";

    private final AccountPeriodService accountPeriodService;

    public AccountPeriodController(MenuPermissionService menuPermissionService,
                                   AccountPeriodService accountPeriodService) {
        super(menuPermissionService);
        this.accountPeriodService = accountPeriodService;
    }

    @GetMapping
    public String listAccountPeriods(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "12") int size,
                                     Model model,
                                     Authentication authentication) {
        // Check view permission
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        // Get paginated data
        Page<AccountPeriodDTO> accountPeriodPage =
                accountPeriodService.getAllAccountPeriodsDTOPaginated(page, size);

        // Add data to model
        model.addAttribute("accountPeriodPage", accountPeriodPage);
        addPaginationToModel(model, accountPeriodPage, page, size);

        // Add dropdown data
        model.addAttribute("periodNumbers", PeriodNumber.values());
        model.addAttribute("periodStatuses", PeriodStatus.values());
        model.addAttribute("fiscalYears", generateFiscalYears());

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveAccountPeriod(@Valid @ModelAttribute("accountPeriod") AccountPeriodDTO accountPeriodDTO,
                                    BindingResult bindingResult,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "12") int size,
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
            accountPeriodDTO.validateBusinessRules();

            if (accountPeriodDTO.getId() == null) {
                // Creating new period
                if (!checkCreatePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }
                accountPeriodService.createAccountPeriod(accountPeriodDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Account period created successfully!");
            } else {
                // Updating existing period
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }
                accountPeriodService.updateAccountPeriod(accountPeriodDTO.getId(), accountPeriodDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Account period updated successfully!");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteAccountPeriod(@PathVariable Long id,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "12") int size,
                                      RedirectAttributes redirectAttributes,
                                      Authentication authentication) {
        // Check delete permission
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            accountPeriodService.deleteAccountPeriod(id);
            redirectAttributes.addFlashAttribute("successMessage", "Account period deleted successfully!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public AccountPeriodDTO viewAccountPeriod(@PathVariable Long id) {
        return accountPeriodService.getAccountPeriodDTOById(id);
    }

    @PostMapping("/close/{id}")
    public String closePeriod(@PathVariable Long id,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "12") int size,
                              RedirectAttributes redirectAttributes,
                              Authentication authentication) {
        // Check edit permission
        if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            // Get user ID from authentication
            Long userId = 1L; // Replace with actual user ID from authentication
            accountPeriodService.closePeriod(id, userId);
            redirectAttributes.addFlashAttribute("successMessage", "Period closed successfully!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @PostMapping("/lock/{id}")
    public String lockPeriod(@PathVariable Long id,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "12") int size,
                             RedirectAttributes redirectAttributes,
                             Authentication authentication) {
        // Check edit permission
        if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            accountPeriodService.lockPeriod(id);
            redirectAttributes.addFlashAttribute("successMessage", "Period locked successfully!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @PostMapping("/reopen/{id}")
    public String reopenPeriod(@PathVariable Long id,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "12") int size,
                               RedirectAttributes redirectAttributes,
                               Authentication authentication) {
        // Check edit permission
        if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            accountPeriodService.reopenPeriod(id);
            redirectAttributes.addFlashAttribute("successMessage", "Period reopened successfully!");
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @PostMapping("/generate")
    public String generatePeriodsForYear(@RequestParam Integer fiscalYear,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "12") int size,
                                         RedirectAttributes redirectAttributes,
                                         Authentication authentication) {
        // Check create permission
        if (!checkCreatePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            accountPeriodService.generatePeriodsForFiscalYear(fiscalYear);
            redirectAttributes.addFlashAttribute("successMessage", "12 periods generated successfully for fiscal year " + fiscalYear + "!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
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