package com.asg.hb.sales.controller;

import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.sales.dto.SetupThanasDTO;
import com.asg.hb.sales.service.SetupDistrictsService;
import com.asg.hb.sales.service.SetupDivisionsService;
import com.asg.hb.sales.service.SetupThanasService;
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
@RequestMapping("/sales/thanas")
public class SetupThanasController extends BasePermissionController {

    private static final String MENU_URL = "/sales/thanas";
    private static final String ENTITY_NAME = "thana";
    private static final String VIEW_NAME = "sales/setupThanasPage";

    private final SetupThanasService thanaService;
    private final SetupDivisionsService divisionService;
    private final SetupDistrictsService districtService;
    private final SetupUpazilasService upazilaService;

    public SetupThanasController(MenuPermissionService menuPermissionService,
                                 SetupThanasService thanaService,
                                 SetupDivisionsService divisionService,
                                 SetupDistrictsService districtService,
                                 SetupUpazilasService upazilaService) {
        super(menuPermissionService);
        this.thanaService = thanaService;
        this.divisionService = divisionService;
        this.districtService = districtService;
        this.upazilaService = upazilaService;
    }

    @GetMapping
    public String listThanas(@RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             Model model,
                             Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<SetupThanasDTO> thanaPage = thanaService.getAllSetupThanasDTOPaginated(page, size);

        model.addAttribute("thanaPage", thanaPage);
        model.addAttribute("divisions", divisionService.getAllSetupDivisionsDTO());
        model.addAttribute("districts", districtService.getAllSetupDistrictsDTO());
        model.addAttribute("upazilas", upazilaService.getAllSetupUpazilasDTO());
        addPaginationToModel(model, thanaPage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveThana(@Valid @ModelAttribute("thana") SetupThanasDTO dto,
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

                thanaService.createSetupThanas(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Thana created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                thanaService.updateSetupThanas(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Thana updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteThana(@PathVariable Long id,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              RedirectAttributes redirectAttributes,
                              Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            thanaService.deleteSetupThanas(id);
            redirectAttributes.addFlashAttribute("successMessage", "Thana deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public SetupThanasDTO viewThana(@PathVariable Long id) {
        return thanaService.getSetupThanasDTOById(id);
    }

    @GetMapping("/by-upazila/{upazilaId}")
    @ResponseBody
    public List<SetupThanasDTO> getThanasByUpazila(@PathVariable Long upazilaId) {
        return thanaService.getSetupThanasByUpazilaId(upazilaId);
    }
}