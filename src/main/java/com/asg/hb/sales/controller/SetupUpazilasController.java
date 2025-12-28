package com.asg.hb.sales.controller;

import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.sales.dto.SetupUpazilasDTO;
import com.asg.hb.sales.service.SetupDistrictsService;
import com.asg.hb.sales.service.SetupDivisionsService;
import com.asg.hb.sales.service.SetupUpazilasService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/sales/upazilas")
public class SetupUpazilasController extends BasePermissionController {

    private static final String MENU_URL = "/sales/upazilas";
    private static final String ENTITY_NAME = "upazila";
    private static final String VIEW_NAME = "sales/setupUpazilasPage";

    private final SetupUpazilasService upazilaService;
    private final SetupDivisionsService divisionService;
    private final SetupDistrictsService districtService;

    public SetupUpazilasController(MenuPermissionService menuPermissionService,
                                   SetupUpazilasService upazilaService,
                                   SetupDivisionsService divisionService,
                                   SetupDistrictsService districtService) {
        super(menuPermissionService);
        this.upazilaService = upazilaService;
        this.divisionService = divisionService;
        this.districtService = districtService;
    }

    @GetMapping
    public String listUpazilas(@RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               Model model,
                               Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<SetupUpazilasDTO> upazilaPage = upazilaService.getAllSetupUpazilasDTOPaginated(page, size);

        model.addAttribute("upazilaPage", upazilaPage);
        model.addAttribute("divisions", divisionService.getAllSetupDivisionsDTO());
        model.addAttribute("districts", districtService.getAllSetupDistrictsDTO());
        addPaginationToModel(model, upazilaPage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveUpazila(@Valid @ModelAttribute("upazila") SetupUpazilasDTO dto,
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

                upazilaService.createSetupUpazilas(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Upazila created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                upazilaService.updateSetupUpazilas(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Upazila updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteUpazila(@PathVariable Long id,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int size,
                                RedirectAttributes redirectAttributes,
                                Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            upazilaService.deleteSetupUpazilas(id);
            redirectAttributes.addFlashAttribute("successMessage", "Upazila deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public SetupUpazilasDTO viewUpazila(@PathVariable Long id) {
        return upazilaService.getSetupUpazilasDTOById(id);
    }

    @GetMapping("/by-district/{districtId}")
    @ResponseBody
    public List<SetupUpazilasDTO> getUpazilasByDistrict(@PathVariable Long districtId) {
        return upazilaService.getSetupUpazilasByDistrictId(districtId);
    }
}