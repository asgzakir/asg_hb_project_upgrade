package com.asg.hb.admin.service;

import com.asg.hb.admin.dto.MenuDTO;
import com.asg.hb.admin.model.Menu;
import com.asg.hb.admin.repository.MenuPermissionRepository;
import com.asg.hb.admin.repository.MenuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MenuHierarchyServiceImpl implements MenuHierarchyService {

    private final MenuRepository menuRepository;
    private final MenuPermissionRepository menuPermissionRepository;

    @Override
    public List<MenuDTO> getAllMenus() {
        return menuRepository.findAll(Sort.by(Sort.Direction.ASC, "displayOrder"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MenuDTO getMenuById(Long id) {
        Menu menu = menuRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Menu not found with id: " + id));
        return convertToDTO(menu);
    }

    @Override
    public MenuDTO createMenu(MenuDTO menuDTO) {
        // Validate menu name uniqueness
        menuRepository.findAll().stream()
                .filter(m -> m.getName().equalsIgnoreCase(menuDTO.getName()))
                .findFirst()
                .ifPresent(m -> {
                    throw new RuntimeException("Menu name already exists: " + menuDTO.getName());
                });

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

    @Override
    public MenuDTO updateMenu(Long id, MenuDTO menuDTO) {
        Menu existingMenu = menuRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Menu not found with id: " + id));

        // Check for circular reference
        if (menuDTO.getParentId() != null) {
            if (menuDTO.getParentId().equals(id)) {
                throw new RuntimeException("A menu cannot be its own parent");
            }

            // Check if the new parent is a descendant
            if (isDescendant(id, menuDTO.getParentId())) {
                throw new RuntimeException("Cannot set a descendant menu as parent. This would create a circular reference.");
            }
        }

        existingMenu.setName(menuDTO.getName());
        existingMenu.setUrl(menuDTO.getUrl());
        existingMenu.setIcon(menuDTO.getIcon());
        existingMenu.setDisplayOrder(menuDTO.getDisplayOrder() != null ? menuDTO.getDisplayOrder() : 0);
        existingMenu.setActive(menuDTO.isActive());
        existingMenu.setDescription(menuDTO.getDescription());

        if (menuDTO.getParentId() != null) {
            Menu parent = menuRepository.findById(menuDTO.getParentId())
                    .orElseThrow(() -> new RuntimeException("Parent menu not found"));
            existingMenu.setParent(parent);
        } else {
            existingMenu.setParent(null);
        }

        Menu updatedMenu = menuRepository.save(existingMenu);
        return convertToDTO(updatedMenu);
    }

    @Override
    public void deleteMenu(Long id) {
        Menu menu = menuRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Menu not found with id: " + id));

        // Check if menu has children
        if (hasChildren(id)) {
            throw new RuntimeException("Cannot delete menu with children. Please delete or reassign child menus first.");
        }

        // Delete related permissions first
        menuPermissionRepository.deleteByMenuId(id);

        // Delete the menu
        menuRepository.delete(menu);
    }

    @Override
    public List<MenuDTO> getMenuTreeStructure() {
        List<Menu> rootMenus = menuRepository.findByParentIsNullOrderByDisplayOrder();
        return rootMenus.stream()
                .map(menu -> buildMenuTreeNode(menu.getId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<MenuDTO> getRootMenus() {
        return menuRepository.findByParentIsNullOrderByDisplayOrder()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<MenuDTO> getChildMenus(Long parentId) {
        Menu parent = menuRepository.findById(parentId)
                .orElseThrow(() -> new RuntimeException("Parent menu not found with id: " + parentId));
        return menuRepository.findByParentOrderByDisplayOrder(parent)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public MenuDTO buildMenuTreeNode(Long menuId) {
        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new RuntimeException("Menu not found with id: " + menuId));

        MenuDTO dto = convertToDTO(menu);

        // Recursively build children
        List<Menu> children = menuRepository.findByParentOrderByDisplayOrder(menu);
        if (!children.isEmpty()) {
            List<MenuDTO> childDTOs = children.stream()
                    .map(child -> buildMenuTreeNode(child.getId()))
                    .collect(Collectors.toList());
            dto.setChildren(childDTOs);
        }

        return dto;
    }

    @Override
    public boolean hasChildren(Long menuId) {
        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new RuntimeException("Menu not found with id: " + menuId));
        List<Menu> children = menuRepository.findByParentOrderByDisplayOrder(menu);
        return !children.isEmpty();
    }

    @Override
    public List<MenuDTO> getAllMenusForDropdown() {
        return menuRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void toggleMenuStatus(Long id) {
        Menu menu = menuRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Menu not found with id: " + id));
        menu.setActive(!menu.isActive());
        menuRepository.save(menu);
    }

    @Override
    public void reorderMenus(List<Map<String, Object>> orderData) {
        for (Map<String, Object> data : orderData) {
            Long menuId = Long.valueOf(data.get("id").toString());
            Integer newOrder = Integer.valueOf(data.get("order").toString());

            Menu menu = menuRepository.findById(menuId)
                    .orElseThrow(() -> new RuntimeException("Menu not found with id: " + menuId));
            menu.setDisplayOrder(newOrder);
            menuRepository.save(menu);
        }
    }

    // Helper method to check if targetId is a descendant of menuId
    private boolean isDescendant(Long menuId, Long targetId) {
        Menu target = menuRepository.findById(targetId).orElse(null);
        if (target == null) return false;

        Menu current = target;
        while (current.getParent() != null) {
            if (current.getParent().getId().equals(menuId)) {
                return true;
            }
            current = current.getParent();
        }
        return false;
    }

    // Utility method for conversion
    private MenuDTO convertToDTO(Menu menu) {
        if (menu == null) {
            return null;
        }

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

        // Initialize children list but don't populate (for tree structure, use buildMenuTreeNode)
        dto.setChildren(new ArrayList<>());

        return dto;
    }
}