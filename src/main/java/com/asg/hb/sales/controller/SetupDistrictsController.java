package com.asg.hb.sales.controller;

import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.sales.dto.SetupDistrictsDTO;
import com.asg.hb.sales.service.SetupDistrictsService;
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
@RequestMapping("/sales/districts")
public class SetupDistrictsController extends BasePermissionController {

    private static final String MENU_URL = "/sales/districts";
    private static final String ENTITY_NAME = "district";
    private static final String VIEW_NAME = "sales/setupDistrictsPage";

    private final SetupDistrictsService districtService;
    private final SetupDivisionsService divisionService;

    public SetupDistrictsController(MenuPermissionService menuPermissionService,
                                    SetupDistrictsService districtService,
                                    SetupDivisionsService divisionService) {
        super(menuPermissionService);
        this.districtService = districtService;
        this.divisionService = divisionService;
    }

    @GetMapping
    public String listDistricts(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int size,
                                Model model,
                                Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<SetupDistrictsDTO> districtPage = districtService.getAllDistrictsDTOPaginated(page, size);

        model.addAttribute("districtPage", districtPage);
        model.addAttribute("divisions", divisionService.getAllSetupDivisionsDTO());
        addPaginationToModel(model, districtPage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveDistrict(@Valid @ModelAttribute("district") SetupDistrictsDTO dto,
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

                districtService.createDistrict(dto);
                redirectAttributes.addFlashAttribute("successMessage", "District created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                districtService.updateDistrict(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "District updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteDistrict(@PathVariable Long id,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 RedirectAttributes redirectAttributes,
                                 Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            districtService.deleteDistrict(id);
            redirectAttributes.addFlashAttribute("successMessage", "District deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public SetupDistrictsDTO viewDistrict(@PathVariable Long id) {
        return districtService.getDistrictDTOById(id);
    }
}