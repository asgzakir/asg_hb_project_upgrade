package com.asg.hb.admin.service;

import com.asg.hb.admin.dto.MenuDTO;
import com.asg.hb.admin.dto.UserMenuDTO;
import com.asg.hb.admin.model.Menu;
import com.asg.hb.admin.model.MenuPermission;
import com.asg.hb.admin.repository.MenuPermissionRepository;
import com.asg.hb.admin.repository.MenuRepository;
import com.asg.hb.admin.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MenuService {

    private final MenuRepository menuRepository;
    private final MenuPermissionRepository menuPermissionRepository;
    private final RoleRepository roleRepository;

    // 📹 Get all menus (for admin view and dropdown)
    @Transactional(readOnly = true)
    public List<MenuDTO> getAllMenus() {
        return menuRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // 📹 Get paginated menus
    @Transactional(readOnly = true)
    public Page<MenuDTO> getAllMenusPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<Menu> menuPage = menuRepository.findAll(pageable);
        return menuPage.map(this::convertToDTO);
    }

    // 📹 Get only active menus
    @Transactional(readOnly = true)
    public List<MenuDTO> getActiveMenus() {
        return menuRepository.findByActiveTrue().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // 📹 Get single menu
    @Transactional(readOnly = true)
    public MenuDTO getMenuById(Long id) {
        Menu menu = menuRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Menu not found with id: " + id));
        return convertToDTO(menu);
    }

    // 📹 Get child menus by parent ID
    @Transactional(readOnly = true)
    public List<MenuDTO> getChildMenus(Long parentId) {
        Menu parent = menuRepository.findById(parentId)
                .orElseThrow(() -> new RuntimeException("Parent menu not found with id: " + parentId));
        return menuRepository.findByParentOrderByDisplayOrder(parent)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // 📹 Create new menu
    @Transactional
    public MenuDTO createMenu(MenuDTO menuDTO) {
        Menu menu = new Menu();
        menu.setName(menuDTO.getName());
        menu.setUrl(menuDTO.getUrl());
        menu.setIcon(menuDTO.getIcon());
        menu.setDisplayOrder(menuDTO.getDisplayOrder() != null ? menuDTO.getDisplayOrder() : 0);
        menu.setActive(menuDTO.isActive());
        menu.setDescription(menuDTO.getDescription());

        if (menuDTO.getParentId() != null) {
            Menu parent = menuRepository.findById(menuDTO.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent menu not found"));
            menu.setParent(parent);
        }

        Menu savedMenu = menuRepository.save(menu);
        return convertToDTO(savedMenu);
    }

    // 📹 Update existing menu
    @Transactional
    public MenuDTO updateMenu(Long id, MenuDTO menuDTO) {
        Menu menu = menuRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Menu not found with id: " + id));

        menu.setName(menuDTO.getName());
        menu.setUrl(menuDTO.getUrl());
        menu.setIcon(menuDTO.getIcon());
        menu.setDisplayOrder(menuDTO.getDisplayOrder() != null ? menuDTO.getDisplayOrder() : 0);
        menu.setActive(menuDTO.isActive());
        menu.setDescription(menuDTO.getDescription());

        if (menuDTO.getParentId() != null) {
            Menu parent = menuRepository.findById(menuDTO.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent menu not found"));
            menu.setParent(parent);
        } else {
            menu.setParent(null);
        }

        Menu updatedMenu = menuRepository.save(menu);
        return convertToDTO(updatedMenu);
    }

    @Transactional
    public void deleteMenu(Long id) {
        // Load menu with its children to avoid lazy initialization issues
        Menu menu = menuRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Menu not found with ID: " + id));

        // Detach all children (set parent to null)
        if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
            for (Menu child : menu.getChildren()) {
                child.setParent(null);
            }
            // Persist the parent null update
            menuRepository.saveAll(menu.getChildren());
        }

        // Delete related permissions first
        menuPermissionRepository.deleteByMenuId(id);

        // Now safely delete the menu itself
        menuRepository.delete(menu);
    }

    // 📹 Get menus visible to user based on role IDs
    @Transactional(readOnly = true)
    public List<UserMenuDTO> getUserMenus(List<Long> roleIds) {
        log.info("=== getUserMenus called ===");
        log.info("Input role IDs: {}", roleIds);

        List<Menu> parentMenus = menuRepository.findMenusByRoleIds(roleIds);
        log.info("Found {} parent menus from repository", parentMenus.size());

        List<UserMenuDTO> userMenus = new ArrayList<>();

        for (Menu menu : parentMenus) {
            log.info("Processing parent menu: {} (ID: {})", menu.getName(), menu.getId());
            UserMenuDTO dto = convertToUserMenuDTO(menu, roleIds);
            if (dto != null) {
                userMenus.add(dto);
            }
        }

        log.info("Returning {} menus total", userMenus.size());
        return userMenus;
    }

    // 📹 Convert Menu to UserMenuDTO with permission checks
    private UserMenuDTO convertToUserMenuDTO(Menu menu, List<Long> roleIds) {
        log.debug("Converting menu: {} for role IDs: {}", menu.getName(), roleIds);

        List<MenuPermission> permissions =
                menuPermissionRepository.findByMenuIdAndRoleIds(menu.getId(), roleIds);

        if (permissions.isEmpty()) {
            log.debug("No permissions found for menu: {} (roles: {})", menu.getName(), roleIds);
            return null;
        }

        MenuPermission p = permissions.get(0);
        if (!p.isCanView()) {
            log.debug("View permission denied for menu: {}", menu.getName());
            return null;
        }

        UserMenuDTO dto = new UserMenuDTO();
        dto.setId(menu.getId());
        dto.setName(menu.getName());
        dto.setUrl(menu.getUrl());
        dto.setIcon(menu.getIcon());
        dto.setCanView(p.isCanView());
        dto.setCanCreate(p.isCanCreate());
        dto.setCanEdit(p.isCanEdit());
        dto.setCanDelete(p.isCanDelete());

        List<Menu> children = menuRepository.findChildMenusByRoleIds(menu.getId(), roleIds);
        for (Menu child : children) {
            UserMenuDTO childDTO = convertToUserMenuDTO(child, roleIds);
            if (childDTO != null) dto.getChildren().add(childDTO);
        }

        return dto;
    }

    // 📹 Convert Menu → MenuDTO
    private MenuDTO convertToDTO(Menu menu) {
        MenuDTO dto = new MenuDTO();
        dto.setId(menu.getId());
        dto.setName(menu.getName());
        dto.setUrl(menu.getUrl());
        dto.setIcon(menu.getIcon());
        dto.setDisplayOrder(menu.getDisplayOrder());
        dto.setActive(menu.isActive());
        dto.setDescription(menu.getDescription());

        if (menu.getParent() != null) {
            dto.setParentId(menu.getParent().getId());
            dto.setParentName(menu.getParent().getName());
        }

        if (menu.getChildren() != null && !menu.getChildren().isEmpty()) {
            dto.setChildren(menu.getChildren().stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList()));
        }

        return dto;
    }

    @Transactional(readOnly = true)
    public List<Menu> getAllMenuEntities() {
        return menuRepository.findAll();
    }
}