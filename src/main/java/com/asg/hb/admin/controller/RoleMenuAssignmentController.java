package com.asg.hb.admin.controller;

import com.asg.hb.admin.dto.RoleMenuAssignmentDTO;
import com.asg.hb.admin.model.Role;
import com.asg.hb.admin.repository.RoleRepository;
import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.admin.service.MenuService;
import com.asg.hb.admin.service.RoleMenuAssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/admin/roles/menu-assignment")
@RequiredArgsConstructor
public class RoleMenuAssignmentController {

    private final RoleRepository roleRepository;
    private final MenuService menuService;
    private final MenuPermissionService menuPermissionService;
    private final RoleMenuAssignmentService roleMenuAssignmentService;

    /**
     * Show role selection page
     */
    @GetMapping
    public String showRoleSelection(Model model) {
        List<Role> roles = roleRepository.findAll();
        model.addAttribute("roles", roles);
        return "admin/roleMenuAssignment";
    }

    /**
     * Show menu assignment page for a specific role
     */
    @GetMapping("/assign/{roleId}")
    public String showMenuAssignment(@PathVariable Long roleId, Model model) {
        try {
            Role role = roleRepository.findById(roleId)
                    .orElseThrow(() -> new RuntimeException("Role not found with ID: " + roleId));

            // Get hierarchical menu structure
            List<RoleMenuAssignmentDTO> menuHierarchy = roleMenuAssignmentService.getMenuHierarchyForRole(roleId);

            model.addAttribute("role", role);
            model.addAttribute("menuHierarchy", menuHierarchy);

            System.out.println("Loading menu assignment for role: " + role.getName());
            System.out.println("Found " + menuHierarchy.size() + " parent menus");

            return "admin/roleMenuAssignmentForm";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("errorMessage", "Error loading menu assignment: " + e.getMessage());
            return "redirect:/admin/roles/menu-assignment";
        }
    }

    // Note: API methods have been moved to RoleMenuAssignmentRestController
}