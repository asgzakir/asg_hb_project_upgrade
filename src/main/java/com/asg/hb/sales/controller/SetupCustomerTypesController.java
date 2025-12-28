package com.asg.hb.sales.controller;

import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.sales.dto.SetupCustomerTypesDTO;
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
@RequestMapping("/sales/customer-types")
public class SetupCustomerTypesController extends BasePermissionController {

    private static final String MENU_URL = "/sales/customer-types";
    private static final String ENTITY_NAME = "customer type";
    private static final String VIEW_NAME = "sales/setupCustomerTypesPage";

    private final SetupCustomerTypesService customerTypeService;

    public SetupCustomerTypesController(MenuPermissionService menuPermissionService,
                                        SetupCustomerTypesService customerTypeService) {
        super(menuPermissionService);
        this.customerTypeService = customerTypeService;
    }

    @GetMapping
    public String listCustomerTypes(@RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size,
                                    Model model,
                                    Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<SetupCustomerTypesDTO> customerTypePage =
                customerTypeService.getAllSetupCustomerTypesDTOPaginated(page, size);

        model.addAttribute("customerTypePage", customerTypePage);
        addPaginationToModel(model, customerTypePage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveCustomerType(@Valid @ModelAttribute("customerType") SetupCustomerTypesDTO dto,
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

                customerTypeService.createSetupCustomerTypes(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Customer Type created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                customerTypeService.updateSetupCustomerTypes(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Customer Type updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteCustomerType(@PathVariable Long id,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     RedirectAttributes redirectAttributes,
                                     Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            customerTypeService.deleteSetupCustomerTypes(id);
            redirectAttributes.addFlashAttribute("successMessage", "Customer Type deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public SetupCustomerTypesDTO viewCustomerType(@PathVariable Long id) {
        return customerTypeService.getSetupCustomerTypesDTOById(id);
    }
}