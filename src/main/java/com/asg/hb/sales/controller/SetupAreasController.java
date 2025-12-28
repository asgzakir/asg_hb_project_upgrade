package com.asg.hb.sales.controller;

import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.sales.dto.SetupAreasDTO;
import com.asg.hb.sales.service.SetupAreasService;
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
@RequestMapping("/sales/areas")
public class SetupAreasController extends BasePermissionController {

    private static final String MENU_URL = "/sales/areas";
    private static final String ENTITY_NAME = "area";
    private static final String VIEW_NAME = "sales/setupAreasPage";

    private final SetupAreasService areaService;
    private final SetupDivisionsService divisionService;

    public SetupAreasController(MenuPermissionService menuPermissionService,
                                SetupAreasService areaService,
                                SetupDivisionsService divisionService) {
        super(menuPermissionService);
        this.areaService = areaService;
        this.divisionService = divisionService;
    }

    @GetMapping
    public String listAreas(@RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "10") int size,
                            Model model,
                            Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<SetupAreasDTO> areaPage = areaService.getAllSetupAreasDTOPaginated(page, size);

        model.addAttribute("areaPage", areaPage);
        model.addAttribute("divisions", divisionService.getAllSetupDivisionsDTO());
        addPaginationToModel(model, areaPage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveArea(@Valid @ModelAttribute("area") SetupAreasDTO dto,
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

                areaService.createSetupAreas(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Area created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                areaService.updateSetupAreas(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Area updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteArea(@PathVariable Long id,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             RedirectAttributes redirectAttributes,
                             Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            areaService.deleteSetupAreas(id);
            redirectAttributes.addFlashAttribute("successMessage", "Area deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public SetupAreasDTO viewArea(@PathVariable Long id) {
        return areaService.getSetupAreasDTOById(id);
    }
}