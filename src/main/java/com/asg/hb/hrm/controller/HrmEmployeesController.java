package com.asg.hb.hrm.controller;

import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.hrm.dto.HrmEmployeesDTO;
import com.asg.hb.hrm.service.HrmEmployeesService;
import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.hrm.service.HrmDepartmentsService;
import com.asg.hb.hrm.service.HrmDesignationsService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/hrm/hrm_employees")
public class HrmEmployeesController extends BasePermissionController {

    private static final String MENU_URL = "/hrm/hrm_employees";
    private static final String ENTITY_NAME = "employee";
    private static final String VIEW_NAME = "hrm/hrmEmployeesPage";

    private final HrmEmployeesService hrmEmployeesService;
    private final HrmDepartmentsService departmentsService;
    private final HrmDesignationsService designationsService;

    public HrmEmployeesController(MenuPermissionService menuPermissionService,
                                  HrmEmployeesService hrmEmployeesService,
                                  HrmDepartmentsService departmentsService,
                                  HrmDesignationsService designationsService) {
        super(menuPermissionService);
        this.hrmEmployeesService = hrmEmployeesService;
        this.departmentsService = departmentsService;
        this.designationsService = designationsService;
    }

    @GetMapping
    public String listHrmEmployees(@RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   Model model,
                                   Authentication authentication) {
        // Check view permission
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        // Get paginated data
        Page<HrmEmployeesDTO> hrmEmployeesPage =
                hrmEmployeesService.getAllHrmEmployeesDTOPaginated(page, size);

        // Add data to model
        model.addAttribute("hrmEmployeesPage", hrmEmployeesPage);
        addPaginationToModel(model, hrmEmployeesPage, page, size);

        // Add dropdown data for departments and designations
        model.addAttribute("departments", departmentsService.getAllHrmDepartmentsDTO());
        model.addAttribute("designations", designationsService.getAllHrmDesignationsDTO());

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveHrmEmployees(@Valid @ModelAttribute("hrmEmployees") HrmEmployeesDTO hrmEmployeesDTO,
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
            // Additional business rule validation
            hrmEmployeesDTO.validateBusinessRules();

            if (hrmEmployeesDTO.getId() == null) {
                // Creating new employee
                if (!checkCreatePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }
                hrmEmployeesService.createHrmEmployees(hrmEmployeesDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Employee created successfully!");
            } else {
                // Updating existing employee
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }
                hrmEmployeesService.updateHrmEmployees(hrmEmployeesDTO.getId(), hrmEmployeesDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Employee updated successfully!");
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
    public String deleteHrmEmployees(@PathVariable Long id,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     RedirectAttributes redirectAttributes,
                                     Authentication authentication) {
        // Check delete permission
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            hrmEmployeesService.deleteHrmEmployees(id);
            redirectAttributes.addFlashAttribute("successMessage", "Employee deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public HrmEmployeesDTO viewHrmEmployees(@PathVariable Long id) {
        return hrmEmployeesService.getHrmEmployeesDTOById(id);
    }
}