package com.asg.hb.hrm.controller;

import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.hrm.dto.HrmDepartmentsDTO;
import com.asg.hb.hrm.service.HrmDepartmentsService;
import com.asg.hb.admin.service.MenuPermissionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/hrm/departments")
public class HrmDepartmentsController extends BasePermissionController {

    private static final String MENU_URL = "/hrm/departments";
    private static final String ENTITY_NAME = "department";
    private static final String VIEW_NAME = "hrm/hrmDepartmentsPage";

    private final HrmDepartmentsService hrmDepartmentsService;

    public HrmDepartmentsController(MenuPermissionService menuPermissionService,
                                    HrmDepartmentsService hrmDepartmentsService) {
        super(menuPermissionService);
        this.hrmDepartmentsService = hrmDepartmentsService;
    }

    @GetMapping
    public String listHrmDepartments(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     Model model,
                                     Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<HrmDepartmentsDTO> hrmDepartmentsPage =
                hrmDepartmentsService.getAllHrmDepartmentsDTOPaginated(page, size);

        model.addAttribute("hrmDepartmentsPage", hrmDepartmentsPage);
        addPaginationToModel(model, hrmDepartmentsPage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveHrmDepartments(@Valid @ModelAttribute("hrmDepartments") HrmDepartmentsDTO dto,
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
                hrmDepartmentsService.createHrmDepartments(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Department created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }
                hrmDepartmentsService.updateHrmDepartments(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Department updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteHrmDepartments(@PathVariable Long id,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       RedirectAttributes redirectAttributes,
                                       Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            hrmDepartmentsService.deleteHrmDepartments(id);
            redirectAttributes.addFlashAttribute("successMessage", "Department deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public HrmDepartmentsDTO viewHrmDepartments(@PathVariable Long id) {
        return hrmDepartmentsService.getHrmDepartmentsDTOById(id);
    }
}