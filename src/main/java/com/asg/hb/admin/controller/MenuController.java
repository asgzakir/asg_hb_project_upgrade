package com.asg.hb.admin.controller;

import com.asg.hb.admin.dto.MenuDTO;
import com.asg.hb.admin.service.MenuService;
import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.common.controller.BasePermissionController;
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
@RequestMapping("/admin/menus")
public class MenuController extends BasePermissionController {

    private static final String MENU_URL = "/admin/menus";
    private static final String ENTITY_NAME = "menu";
    private static final String VIEW_NAME = "admin/menuIndex";

    private final MenuService menuService;

    public MenuController(MenuPermissionService menuPermissionService,
                          MenuService menuService) {
        super(menuPermissionService);
        this.menuService = menuService;
    }

    @GetMapping
    public String listMenus(@RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "10") int size,
                            Model model,
                            Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<MenuDTO> menuPage = menuService.getAllMenusPaginated(page, size);

        model.addAttribute("menuPage", menuPage);
        model.addAttribute("parentMenus", menuService.getAllMenus());
        addPaginationToModel(model, menuPage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveMenu(@Valid @ModelAttribute("menu") MenuDTO dto,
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
            dto.validateBusinessRules();

            if (dto.getId() == null) {
                if (!checkCreatePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                menuService.createMenu(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Menu created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                menuService.updateMenu(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Menu updated successfully!");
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
    public String deleteMenu(@PathVariable Long id,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             RedirectAttributes redirectAttributes,
                             Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            menuService.deleteMenu(id);
            redirectAttributes.addFlashAttribute("successMessage", "Menu deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/by-parent/{parentId}")
    @ResponseBody
    public List<MenuDTO> getMenusByParent(@PathVariable Long parentId) {
        return menuService.getChildMenus(parentId);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public MenuDTO viewMenu(@PathVariable Long id) {
        return menuService.getMenuById(id);
    }
}