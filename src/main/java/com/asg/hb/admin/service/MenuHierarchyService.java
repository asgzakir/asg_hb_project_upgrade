package com.asg.hb.admin.service;

import com.asg.hb.admin.dto.MenuDTO;
import java.util.List;
import java.util.Map;

public interface MenuHierarchyService {

    // Basic CRUD operations
    List<MenuDTO> getAllMenus();
    MenuDTO getMenuById(Long id);
    MenuDTO createMenu(MenuDTO menuDTO);
    MenuDTO updateMenu(Long id, MenuDTO menuDTO);
    void deleteMenu(Long id);

    // Tree structure methods
    List<MenuDTO> getMenuTreeStructure();
    List<MenuDTO> getRootMenus();
    List<MenuDTO> getChildMenus(Long parentId);
    MenuDTO buildMenuTreeNode(Long menuId);

    // Utility methods
    boolean hasChildren(Long menuId);
    List<MenuDTO> getAllMenusForDropdown();
    void toggleMenuStatus(Long id);
    void reorderMenus(List<Map<String, Object>> orderData);
}