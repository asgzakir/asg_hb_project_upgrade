package com.asg.hb.sales.controller;

import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.sales.dto.SetupMarketsDTO;
import com.asg.hb.sales.service.SetupAreasService;
import com.asg.hb.sales.service.SetupDivisionsService;
import com.asg.hb.sales.service.SetupMarketsService;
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
@RequestMapping("/sales/markets")
public class SetupMarketsController extends BasePermissionController {

    private static final String MENU_URL = "/sales/markets";
    private static final String ENTITY_NAME = "market";
    private static final String VIEW_NAME = "sales/setupMarketsPage";

    private final SetupMarketsService marketService;
    private final SetupDivisionsService divisionService;
    private final SetupAreasService areaService;

    public SetupMarketsController(MenuPermissionService menuPermissionService,
                                  SetupMarketsService marketService,
                                  SetupDivisionsService divisionService,
                                  SetupAreasService areaService) {
        super(menuPermissionService);
        this.marketService = marketService;
        this.divisionService = divisionService;
        this.areaService = areaService;
    }

    @GetMapping
    public String listMarkets(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              Model model,
                              Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<SetupMarketsDTO> marketPage = marketService.getAllSetupMarketsDTOPaginated(page, size);

        model.addAttribute("marketPage", marketPage);
        model.addAttribute("divisions", divisionService.getAllSetupDivisionsDTO());
        model.addAttribute("areas", areaService.getAllSetupAreasDTO());
        addPaginationToModel(model, marketPage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveMarket(@Valid @ModelAttribute("market") SetupMarketsDTO dto,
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

                marketService.createSetupMarkets(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Market created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                marketService.updateSetupMarkets(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Market updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteMarket(@PathVariable Long id,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               RedirectAttributes redirectAttributes,
                               Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            marketService.deleteSetupMarkets(id);
            redirectAttributes.addFlashAttribute("successMessage", "Market deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public SetupMarketsDTO viewMarket(@PathVariable Long id) {
        return marketService.getSetupMarketsDTOById(id);
    }

    @GetMapping("/by-area/{areaId}")
    @ResponseBody
    public List<SetupMarketsDTO> getMarketsByArea(@PathVariable Long areaId) {
        return marketService.getSetupMarketsByAreaId(areaId);
    }
}