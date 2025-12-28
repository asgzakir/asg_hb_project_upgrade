package com.asg.hb.admin.controller;

import com.asg.hb.admin.dto.MenuDTO;
import com.asg.hb.admin.service.MenuHierarchyService;
import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.common.controller.BasePermissionController;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/menu-hierarchy")
public class MenuHierarchyController extends BasePermissionController {

    private static final String MENU_URL = "/admin/menu-hierarchy";
    private static final String ENTITY_NAME = "menu";
    private static final String VIEW_NAME = "admin/menuHierarchyPage";

    private final MenuHierarchyService menuHierarchyService;

    public MenuHierarchyController(MenuPermissionService menuPermissionService,
                                   MenuHierarchyService menuHierarchyService) {
        super(menuPermissionService);
        this.menuHierarchyService = menuHierarchyService;
    }

    @GetMapping
    public String listMenuHierarchy(Model model, Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        List<MenuDTO> menuTree = menuHierarchyService.getMenuTreeStructure();

        model.addAttribute("menuTree", menuTree);
        model.addAttribute("allMenus", menuHierarchyService.getAllMenusForDropdown());

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveMenu(@Valid @ModelAttribute("menu") MenuDTO dto,
                           BindingResult bindingResult,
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
            return "redirect:" + MENU_URL;
        }

        try {
            if (dto.getId() == null) {
                if (!checkCreatePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return "redirect:" + MENU_URL;
                }

                menuHierarchyService.createMenu(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Menu created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return "redirect:" + MENU_URL;
                }

                menuHierarchyService.updateMenu(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Menu updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return "redirect:" + MENU_URL;
    }

    @GetMapping("/delete/{id}")
    public String deleteMenu(@PathVariable Long id,
                             RedirectAttributes redirectAttributes,
                             Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return "redirect:" + MENU_URL;
        }

        try {
            menuHierarchyService.deleteMenu(id);
            redirectAttributes.addFlashAttribute("successMessage", "Menu deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return "redirect:" + MENU_URL;
    }

    @GetMapping("/toggle-status/{id}")
    public String toggleMenuStatus(@PathVariable Long id,
                                   RedirectAttributes redirectAttributes,
                                   Authentication authentication) {
        if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return "redirect:" + MENU_URL;
        }

        try {
            menuHierarchyService.toggleMenuStatus(id);
            redirectAttributes.addFlashAttribute("successMessage", "Menu status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return "redirect:" + MENU_URL;
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public MenuDTO viewMenu(@PathVariable Long id) {
        return menuHierarchyService.getMenuById(id);
    }

    // API endpoints for AJAX operations
    @GetMapping("/api/children/{parentId}")
    @ResponseBody
    public ResponseEntity<List<MenuDTO>> getChildMenus(@PathVariable Long parentId) {
        List<MenuDTO> children = menuHierarchyService.getChildMenus(parentId);
        return ResponseEntity.ok(children);
    }

    @GetMapping("/api/menu/{id}")
    @ResponseBody
    public ResponseEntity<MenuDTO> getMenu(@PathVariable Long id) {
        MenuDTO menu = menuHierarchyService.getMenuById(id);
        return ResponseEntity.ok(menu);
    }

    @GetMapping("/api/root-menus")
    @ResponseBody
    public ResponseEntity<List<MenuDTO>> getRootMenus() {
        List<MenuDTO> rootMenus = menuHierarchyService.getRootMenus();
        return ResponseEntity.ok(rootMenus);
    }

    @PostMapping("/api/reorder")
    @ResponseBody
    public ResponseEntity<Map<String, String>> reorderMenus(@RequestBody List<Map<String, Object>> orderData,
                                                            Authentication authentication) {
        // Get user's role names for reorder permission check
        List<String> roleNames = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.replace("ROLE_", ""))
                .collect(Collectors.toList());

        // Get permissions
        Map<String, Boolean> permissions = menuPermissionService
                .getMenuPermissionsByUrl(MENU_URL, roleNames);

        Map<String, String> response = new HashMap<>();

        if (!permissions.get("canEdit")) {
            response.put("status", "error");
            response.put("message", "You don't have permission to reorder menus.");
            return ResponseEntity.ok(response);
        }

        try {
            menuHierarchyService.reorderMenus(orderData);
            response.put("status", "success");
            response.put("message", "Menu order updated successfully!");
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return ResponseEntity.ok(response);
    }
}