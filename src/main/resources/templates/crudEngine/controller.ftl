package ${packageName}.controller;

import ${packageName}.dto.${entityName}DTO;
import ${packageName}.service.${entityName}Service;
import com.asg.hb.admin.service.MenuPermissionService;
<#list relationships as rel>
import ${rel.targetPackage?replace(".model", ".service")}.${rel.targetEntity}Service;
</#list>
import lombok.RequiredArgsConstructor;
<#if hasPagination>
import org.springframework.data.domain.Page;
</#if>
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("${menuUrl}")
@RequiredArgsConstructor
public class ${entityName}Controller {

    private final ${entityName}Service ${entityNameCamel}Service;
    private final MenuPermissionService menuPermissionService;
<#list relationships as rel>
    private final ${rel.targetEntity}Service ${rel.fieldName}Service;
</#list>

    @GetMapping
    public String list${entityName}(@RequestParam(defaultValue = "0") int page,
                              @RequestParam(defaultValue = "10") int size,
                              Model model,
                              Authentication authentication) {
        // Get user's role names
        List<String> roleNames = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.replace("ROLE_", "")) // Remove ROLE_ prefix
                .collect(Collectors.toList());

        // Get permissions for this menu
        Map<String, Boolean> permissions = menuPermissionService
                .getMenuPermissionsByUrl("${menuUrl}", roleNames);

        // Check if user has view permission
        if (!permissions.get("canView")) {
            model.addAttribute("errorMessage", "You don't have permission to view this page.");
            return "error/403"; // Return forbidden page
        }

<#if hasPagination>
        // Get paginated ${entityName}
        Page<${entityName}DTO> ${entityNameCamel}Page = ${entityNameCamel}Service.getAll${entityName}DTOPaginated(page, size);

        // Add data to model
        model.addAttribute("${entityNameCamel}Page", ${entityNameCamel}Page);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", ${entityNameCamel}Page.getTotalPages());
        model.addAttribute("totalElements", ${entityNameCamel}Page.getTotalElements());
<#else>
        // Get all ${entityName}
        List<${entityName}DTO> ${entityNameCamel}List = ${entityNameCamel}Service.getAll${entityName}DTO();
        model.addAttribute("${entityNameCamel}List", ${entityNameCamel}List);
</#if>
<#list relationships as rel>
        model.addAttribute("${rel.fieldName}", ${rel.fieldName}Service.getAll${rel.targetEntity}DTO());
</#list>

        // Add permissions to model for frontend
        model.addAttribute("permissions", permissions);

        return "${moduleName}/${entityNameLower}Page";
    }

    @PostMapping("/save")
    public String save${entityName}(@ModelAttribute("${entityNameCamel}") ${entityName}DTO ${entityNameCamel}DTO,
<#if hasPagination>
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
</#if>
                             RedirectAttributes redirectAttributes,
                             Authentication authentication) {
        // Get user's role names
        List<String> roleNames = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.replace("ROLE_", ""))
                .collect(Collectors.toList());

        // Get permissions
        Map<String, Boolean> permissions = menuPermissionService
                .getMenuPermissionsByUrl("${menuUrl}", roleNames);

        try {
            if (${entityNameCamel}DTO.getId() == null) {
                // Creating new ${entityName}
                if (!permissions.get("canCreate")) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "You don't have permission to create ${entityNameLower}.");
                    return "redirect:${menuUrl}<#if hasPagination>?page=" + page + "&size=" + size</#if>;
                }
                ${entityNameCamel}Service.create${entityName}(${entityNameCamel}DTO);
                redirectAttributes.addFlashAttribute("successMessage", "${entityName} created successfully!");
            } else {
                // Updating existing ${entityName}
                if (!permissions.get("canEdit")) {
                    redirectAttributes.addFlashAttribute("errorMessage",
                            "You don't have permission to edit ${entityNameLower}.");
                    return "redirect:${menuUrl}<#if hasPagination>?page=" + page + "&size=" + size</#if>;
                }
                ${entityNameCamel}Service.update${entityName}(${entityNameCamel}DTO.getId(), ${entityNameCamel}DTO);
                redirectAttributes.addFlashAttribute("successMessage", "${entityName} updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:${menuUrl}<#if hasPagination>?page=" + page + "&size=" + size</#if>;
    }

    @GetMapping("/delete/{id}")
    public String delete${entityName}(@PathVariable Long id,
<#if hasPagination>
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
</#if>
                               RedirectAttributes redirectAttributes,
                               Authentication authentication) {
        // Get user's role names
        List<String> roleNames = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.replace("ROLE_", ""))
                .collect(Collectors.toList());

        // Get permissions
        Map<String, Boolean> permissions = menuPermissionService
                .getMenuPermissionsByUrl("${menuUrl}", roleNames);

        // Check delete permission
        if (!permissions.get("canDelete")) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to delete ${entityNameLower}.");
            return "redirect:${menuUrl}<#if hasPagination>?page=" + page + "&size=" + size</#if>;
        }

        try {
            ${entityNameCamel}Service.delete${entityName}(id);
            redirectAttributes.addFlashAttribute("successMessage", "${entityName} deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:${menuUrl}<#if hasPagination>?page=" + page + "&size=" + size</#if>;
    }
}
