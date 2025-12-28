package com.asg.hb.admin.config;

import com.asg.hb.admin.dto.UserMenuDTO;
import com.asg.hb.admin.model.Role;
import com.asg.hb.admin.model.User;
import com.asg.hb.admin.repository.RoleRepository;
import com.asg.hb.admin.repository.UserRepository;
import com.asg.hb.admin.service.MenuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class MenuControllerAdvice {

    private final MenuService menuService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @ModelAttribute("userMenus")
    public List<UserMenuDTO> getUserMenus(HttpServletRequest request) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication != null && authentication.isAuthenticated()
                    && !"anonymousUser".equals(authentication.getPrincipal().toString())) {

                String username = authentication.getName();
                log.info("Loading menus for logged-in user: {}", username);

                User user = userRepository.findByUsername(username)
                        .orElse(null);

                if (user == null) {
                    log.warn("No user found with username: {}", username);
                    return new ArrayList<>();
                }

                // ✅ Extract Role IDs
                List<Long> roleIds = user.getRoles().stream()
                        .map(Role::getId)
                        .collect(Collectors.toList());

                log.info("User roles: {} (IDs: {})",
                        user.getRoles().stream().map(Role::getName).toList(), roleIds);

                // ✅ Fetch menus based on role IDs
                List<UserMenuDTO> menus = menuService.getUserMenus(roleIds);
                log.info("Found {} menus for user {}", menus.size(), username);

                // ✅ Mark active menu based on current request URI
                String currentPath = request.getRequestURI();
                String contextPath = request.getContextPath();

                // Remove context path to get the actual path
                if (contextPath != null && !contextPath.isEmpty()) {
                    currentPath = currentPath.substring(contextPath.length());
                }

                log.debug("Current request path: {}", currentPath);
                setActiveMenu(menus, currentPath);

                return menus;
            }
        } catch (Exception e) {
            log.error("Error loading user menus", e);
        }

        return new ArrayList<>();
    }

    /**
     * Recursively mark the active menu item and its parent hierarchy
     * @param menus List of menu items to check
     * @param currentPath Current request path
     * @return true if any child was marked active (for parent highlighting)
     */
    private boolean setActiveMenu(List<UserMenuDTO> menus, String currentPath) {
        if (menus == null || menus.isEmpty()) {
            return false;
        }

        boolean childIsActive = false;

        for (UserMenuDTO menu : menus) {
            // Reset active state first
            menu.setActive(false);

            // Check if this menu's URL matches the current path
            boolean isDirectMatch = currentPath.equals(menu.getUrl()) ||
                    currentPath.startsWith(menu.getUrl() + "/");

            // Recursively check children
            boolean hasActiveChild = false;
            if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
                hasActiveChild = setActiveMenu(menu.getChildren(), currentPath);
            }

            // Mark as active if direct match or has active child
            if (isDirectMatch || hasActiveChild) {
                menu.setActive(true);
                childIsActive = true;
                log.debug("Marked menu '{}' as active (URL: {})", menu.getName(), menu.getUrl());
            }
        }

        return childIsActive;
    }
}