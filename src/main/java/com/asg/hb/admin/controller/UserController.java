package com.asg.hb.admin.controller;

import com.asg.hb.admin.dto.UserDTO;
import com.asg.hb.admin.model.Role;
import com.asg.hb.admin.model.User;
import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.admin.service.RoleService;
import com.asg.hb.admin.service.UserService;
import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.hrm.model.HrmEmployees;
import com.asg.hb.hrm.service.HrmEmployeesService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/admin/users")
public class UserController extends BasePermissionController {

    private static final String MENU_URL = "/admin/users";
    private static final String ENTITY_NAME = "user";
    private static final String VIEW_NAME = "admin/userIndex";

    private final UserService userService;
    private final RoleService roleService;
    private final HrmEmployeesService hrmEmployeesService;

    public UserController(MenuPermissionService menuPermissionService,
                          UserService userService,
                          RoleService roleService,
                          HrmEmployeesService hrmEmployeesService) {
        super(menuPermissionService);
        this.userService = userService;
        this.roleService = roleService;
        this.hrmEmployeesService = hrmEmployeesService;
    }

    @GetMapping
    public String listUsers(@RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "10") int size,
                            Model model,
                            Authentication authentication) {
        if (!checkViewPermission(MENU_URL, authentication, model)) {
            return "error/403";
        }

        Page<User> userPage = userService.getAllUsersPaginated(page, size);

        model.addAttribute("userPage", userPage);
        model.addAttribute("rolesList", roleService.getAllRoles());

        // 🔥 FIX: Add employees list to model
        model.addAttribute("employeesList", hrmEmployeesService.getAllHrmEmployees());

        addPaginationToModel(model, userPage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveUser(@ModelAttribute("user") UserDTO userDTO,
                           @RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "10") int size,
                           RedirectAttributes redirectAttributes,
                           Authentication authentication) {

        boolean isNewUser = (userDTO.getId() == null);

        // IMPORTANT: Clean password field FIRST - if empty or whitespace, set to null
        // This prevents empty string from being validated
        if (userDTO.getPassword() != null && userDTO.getPassword().trim().isEmpty()) {
            userDTO.setPassword(null);
        }

        // Manual validation since we removed @Valid to avoid password validation issues
        StringBuilder validationErrors = new StringBuilder();

        // Validate username
        if (userDTO.getUsername() == null || userDTO.getUsername().trim().isEmpty()) {
            validationErrors.append("Username is required; ");
        } else if (userDTO.getUsername().length() < 3 || userDTO.getUsername().length() > 50) {
            validationErrors.append("Username must be between 3 and 50 characters; ");
        } else if (!userDTO.getUsername().matches("^[a-zA-Z0-9_-]+$")) {
            validationErrors.append("Username can only contain letters, numbers, hyphens, and underscores; ");
        }

        // Validate fullname
        if (userDTO.getFullname() == null || userDTO.getFullname().trim().isEmpty()) {
            validationErrors.append("Full name is required; ");
        } else if (userDTO.getFullname().length() < 2 || userDTO.getFullname().length() > 100) {
            validationErrors.append("Full name must be between 2 and 100 characters; ");
        }

        // Validate email
        if (userDTO.getEmail() == null || userDTO.getEmail().trim().isEmpty()) {
            validationErrors.append("Email is required; ");
        } else if (!userDTO.getEmail().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            validationErrors.append("Invalid email format; ");
        } else if (userDTO.getEmail().length() > 100) {
            validationErrors.append("Email cannot exceed 100 characters; ");
        }

        if (userDTO.getEmployeeId() == null) {
            validationErrors.append("Employee is required; ");
        }

        // Check if there are validation errors
        if (validationErrors.length() > 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "Validation errors: " + validationErrors.toString());
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            // Additional business rule validation
            userDTO.validateBusinessRules(isNewUser);

            // Get employee
            HrmEmployees employee = hrmEmployeesService.getHrmEmployeesById(userDTO.getEmployeeId());
            if (employee == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Employee not found with id: " + userDTO.getEmployeeId());
                return buildRedirectUrl(MENU_URL, page, size);
            }

            if (isNewUser) {
                if (!checkCreatePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                // Validate password for new user
                if (userDTO.getPassword() == null || userDTO.getPassword().trim().isEmpty()) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "Password is required for new users.");
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                User newUser = new User();
                newUser.setUsername(userDTO.getUsername());
                newUser.setFullname(userDTO.getFullname());
                newUser.setEmail(userDTO.getEmail());
                newUser.setHrmEmployees(employee);
                newUser.setEnabled(userDTO.isEnabled());
                newUser.setCanApprove(userDTO.isCanApprove());
                newUser.setCanReject(userDTO.isCanReject());

                // Map selected role IDs to Role objects
                Set<Role> selectedRoles = new HashSet<>();
                if (userDTO.getRoleIds() != null) {
                    for (Long roleId : userDTO.getRoleIds()) {
                        Role role = roleService.getRoleById(roleId);
                        if (role != null) selectedRoles.add(role);
                    }
                }
                newUser.setRoles(selectedRoles);

                userService.createUser(newUser, userDTO.getPassword());
                redirectAttributes.addFlashAttribute("successMessage", "User created successfully!");
            } else {
                if (!checkEditPermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
                    return buildRedirectUrl(MENU_URL, page, size);
                }

                User existingUser = userService.getUserById(userDTO.getId());
                existingUser.setUsername(userDTO.getUsername());
                existingUser.setFullname(userDTO.getFullname());
                existingUser.setEmail(userDTO.getEmail());
                existingUser.setHrmEmployees(employee);
                existingUser.setEnabled(userDTO.isEnabled());
                existingUser.setCanApprove(userDTO.isCanApprove());
                existingUser.setCanReject(userDTO.isCanReject());

                // Map selected role IDs to Role objects
                Set<Role> selectedRoles = new HashSet<>();
                if (userDTO.getRoleIds() != null) {
                    for (Long roleId : userDTO.getRoleIds()) {
                        Role role = roleService.getRoleById(roleId);
                        if (role != null) selectedRoles.add(role);
                    }
                }
                existingUser.setRoles(selectedRoles);

                // Update password only if provided
                if (userDTO.getPassword() != null && !userDTO.getPassword().trim().isEmpty()) {
                    userService.updateUserWithPassword(existingUser, userDTO.getPassword());
                } else {
                    // Password is null or empty, keep existing password
                    userService.updateUser(existingUser);
                }

                redirectAttributes.addFlashAttribute("successMessage", "User updated successfully!");
            }
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Validation Error: " + e.getMessage());
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             RedirectAttributes redirectAttributes,
                             Authentication authentication) {
        if (!checkDeletePermission(MENU_URL, authentication, redirectAttributes, ENTITY_NAME)) {
            return buildRedirectUrl(MENU_URL, page, size);
        }

        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "User deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(MENU_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public User viewUser(@PathVariable Long id) {
        return userService.getUserById(id);
    }
}