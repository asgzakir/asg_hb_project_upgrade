package com.asg.hb.sales.controller;

import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.sales.dto.SetupCustomerSubTypesDTO;
import com.asg.hb.sales.service.SetupCustomerSubTypesService;
import com.asg.hb.sales.service.SetupCustomerTypesService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/sales/customer-sub-types")
public class SetupCustomerSubTypesController extends BasePermissionController {

    private static final String MENU_URL = "/sales/customer-sub-types";
    private static final String ENTITY_NAME = "customer sub-type";
    private static final String VIEW_NAME = "sales/setupCustomerSubTypesPage";

    private final SetupCustomerSubTypesService subTypeService;
    private final SetupCustomerTypesService customerTypeService;

    public SetupCustomerSubTypesController(MenuPermissionService menuPermissionService,
                                           SetupCustomerSubTypesService subTypeService,
                                           SetupCustomerTypesService customerTypeService) {
        super(menuPermissionService);
        this.subTypeService = subTypeService;
        this.customerTypeService = customerTypeService;
    }

    @GetMapping
    public String listCustomerSubTypes(@RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       Model model,
                                       Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<SetupCustomerSubTypesDTO> customerSubTypePage =
                subTypeService.getAllSetupCustomerSubTypesDTOPaginated(page, size);

        model.addAttribute("customerSubTypePage", customerSubTypePage);
        model.addAttribute("customerTypes", customerTypeService.getAllSetupCustomerTypesDTO());
        addPaginationToModel(model, customerSubTypePage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveCustomerSubType(@Valid @ModelAttribute("customerSubType") SetupCustomerSubTypesDTO dto,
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

                subTypeService.createSetupCustomerSubTypes(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Customer sub-type created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                subTypeService.updateSetupCustomerSubTypes(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Customer sub-type updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteCustomerSubType(@PathVariable Long id,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        RedirectAttributes redirectAttributes,
                                        Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            subTypeService.deleteSetupCustomerSubTypes(id);
            redirectAttributes.addFlashAttribute("successMessage", "Customer sub-type deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public SetupCustomerSubTypesDTO viewCustomerSubType(@PathVariable Long id) {
        return subTypeService.getSetupCustomerSubTypesDTOById(id);
    }
}