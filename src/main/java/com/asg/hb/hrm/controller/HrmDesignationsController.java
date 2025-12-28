package com.asg.hb.hrm.controller;

import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.hrm.dto.HrmDesignationsDTO;
import com.asg.hb.hrm.service.HrmDesignationsService;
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
@RequestMapping("/hrm/designations")
public class HrmDesignationsController extends BasePermissionController {

    private static final String MENU_URL = "/hrm/designations";
    private static final String ENTITY_NAME = "designation";
    private static final String VIEW_NAME = "hrm/hrmDesignationsPage";

    private final HrmDesignationsService hrmDesignationsService;

    public HrmDesignationsController(MenuPermissionService menuPermissionService,
                                     HrmDesignationsService hrmDesignationsService) {
        super(menuPermissionService);
        this.hrmDesignationsService = hrmDesignationsService;
    }

    @GetMapping
    public String listHrmDesignations(@RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      Model model,
                                      Authentication authentication) {
        // Check view permission
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        // Get paginated data
        Page<HrmDesignationsDTO> hrmDesignationsPage =
                hrmDesignationsService.getAllHrmDesignationsDTOPaginated(page, size);

        // Add data to model
        model.addAttribute("hrmDesignationsPage", hrmDesignationsPage);
        addPaginationToModel(model, hrmDesignationsPage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveHrmDesignations(@Valid @ModelAttribute("hrmDesignations") HrmDesignationsDTO hrmDesignationsDTO,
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
            if (hrmDesignationsDTO.getId() == null) {
                // Creating new designation
                if (!checkCreatePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }
                hrmDesignationsService.createHrmDesignations(hrmDesignationsDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Designation created successfully!");
            } else {
                // Updating existing designation
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }
                hrmDesignationsService.updateHrmDesignations(hrmDesignationsDTO.getId(), hrmDesignationsDTO);
                redirectAttributes.addFlashAttribute("successMessage", "Designation updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteHrmDesignations(@PathVariable Long id,
                                        @RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        RedirectAttributes redirectAttributes,
                                        Authentication authentication) {
        // Check delete permission
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            hrmDesignationsService.deleteHrmDesignations(id);
            redirectAttributes.addFlashAttribute("successMessage", "Designation deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public HrmDesignationsDTO viewHrmDesignations(@PathVariable Long id) {
        return hrmDesignationsService.getHrmDesignationsDTOById(id);
    }
}