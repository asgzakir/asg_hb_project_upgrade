package com.asg.hb.sales.controller;

import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.sales.dto.SetupUnitsDTO;
import com.asg.hb.sales.service.SetupUnitsService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/sales/setup_units")
public class SetupUnitsController extends BasePermissionController {

    private static final String MENU_URL = "/sales/setup_units";
    private static final String ENTITY_NAME = "setup unit";
    private static final String VIEW_NAME = "sales/setupUnitsPage";

    private final SetupUnitsService setupUnitsService;

    public SetupUnitsController(MenuPermissionService menuPermissionService,
                                SetupUnitsService setupUnitsService) {
        super(menuPermissionService);
        this.setupUnitsService = setupUnitsService;
    }

    @GetMapping
    public String listSetupUnits(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 Model model,
                                 Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<SetupUnitsDTO> setupUnitsPage = setupUnitsService.getAllSetupUnitsDTOPaginated(page, size);

        model.addAttribute("setupUnitsPage", setupUnitsPage);
        addPaginationToModel(model, setupUnitsPage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveSetupUnits(@Valid @ModelAttribute("setupUnits") SetupUnitsDTO dto,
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

                setupUnitsService.createSetupUnits(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Setup Unit created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                setupUnitsService.updateSetupUnits(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Setup Unit updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteSetupUnits(@PathVariable Long id,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   RedirectAttributes redirectAttributes,
                                   Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            setupUnitsService.deleteSetupUnits(id);
            redirectAttributes.addFlashAttribute("successMessage", "Setup Unit deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public SetupUnitsDTO viewSetupUnits(@PathVariable Long id) {
        return setupUnitsService.getSetupUnitsDTOById(id);
    }
}