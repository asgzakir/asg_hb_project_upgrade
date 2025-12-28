package com.asg.hb.sales.controller;

import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.sales.dto.SetupDivisionsDTO;
import com.asg.hb.sales.service.SetupDivisionsService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/sales/divisions")
public class SetupDivisionsController extends BasePermissionController {

    private static final String MENU_URL = "/sales/divisions";
    private static final String ENTITY_NAME = "division";
    private static final String VIEW_NAME = "sales/setupDivisionsPage";

    private final SetupDivisionsService divisionService;

    public SetupDivisionsController(MenuPermissionService menuPermissionService,
                                    SetupDivisionsService divisionService) {
        super(menuPermissionService);
        this.divisionService = divisionService;
    }

    @GetMapping
    public String listDivisions(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int size,
                                Model model,
                                Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<SetupDivisionsDTO> divisionPage = divisionService.getAllDivisionsDTOPaginated(page, size);

        model.addAttribute("divisionPage", divisionPage);
        addPaginationToModel(model, divisionPage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveDivision(@Valid @ModelAttribute("division") SetupDivisionsDTO dto,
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

                divisionService.createDivision(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Division created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                divisionService.updateDivision(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Division updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteDivision(@PathVariable Long id,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 RedirectAttributes redirectAttributes,
                                 Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            divisionService.deleteDivision(id);
            redirectAttributes.addFlashAttribute("successMessage", "Division deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public SetupDivisionsDTO viewDivision(@PathVariable Long id) {
        return divisionService.getDivisionDTOById(id);
    }
}