package com.asg.hb.admin.security;

import com.asg.hb.admin.model.Role;
import com.asg.hb.admin.repository.RoleRepository;
import com.asg.hb.admin.service.MenuPermissionService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Aspect
@Component
@RequiredArgsConstructor
public class MenuPermissionAspect {

    private final MenuPermissionService menuPermissionService;
    private final RoleRepository roleRepository;

    @Around("@annotation(checkMenuPermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint, CheckMenuPermission checkMenuPermission)
            throws Throwable {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("User is not authenticated");
        }

        // 🔹 Get role names from Spring Security
        List<String> roleNames = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.startsWith("ROLE_") ? role.substring(5) : role) // remove prefix
                .collect(Collectors.toList());

        // 🔹 Convert to Role IDs
        List<Long> roleIds = roleRepository.findByNameIn(roleNames).stream()
                .map(Role::getId)
                .collect(Collectors.toList());

        if (roleIds.isEmpty()) {
            throw new AccessDeniedException("Access denied: No valid roles found for this user");
        }

        long menuId = checkMenuPermission.menuId();
        String permissionType = checkMenuPermission.permission();

        boolean hasPermission = menuPermissionService.hasPermission(menuId, roleIds, permissionType);

        if (!hasPermission) {
            throw new AccessDeniedException("Access denied: User lacks "
                    + permissionType + " permission for menu ID " + menuId);
        }

        return joinPoint.proceed();
    }
}
