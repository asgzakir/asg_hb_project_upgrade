package com.asg.hb.admin.repository;

import com.asg.hb.admin.model.Menu;
import com.asg.hb.admin.model.MenuPermission;
import com.asg.hb.admin.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuPermissionRepository extends JpaRepository<MenuPermission, Long> {

    List<MenuPermission> findByMenu(Menu menu);

    List<MenuPermission> findByRole(Role role);

    Optional<MenuPermission> findByMenuAndRole(Menu menu, Role role);

    @Query("""
            SELECT mp FROM MenuPermission mp 
            WHERE mp.menu.id = :menuId AND mp.role.id IN :roleIds
            """)
    List<MenuPermission> findByMenuIdAndRoleIds(@Param("menuId") Long menuId,
                                                @Param("roleIds") List<Long> roleIds);

    @Modifying
    @Transactional
    @Query("DELETE FROM MenuPermission mp WHERE mp.menu = :menu")
    void deleteByMenu(@Param("menu") Menu menu);

    @Query("""
                SELECT DISTINCT m FROM Menu m
                JOIN MenuPermission mp ON mp.menu = m
                WHERE mp.role.id IN :roleIds
                  AND mp.canView = true
                  AND (m.parent IS NULL OR m.parent.id IS NULL)
                ORDER BY m.displayOrder ASC
            """)
    List<Menu> findMenusByRoleIds(@Param("roleIds") List<Long> roleIds);

    @Query("""
                SELECT DISTINCT m FROM Menu m
                JOIN MenuPermission mp ON mp.menu = m
                WHERE mp.role.id IN :roleIds
                  AND mp.canView = true
                  AND m.parent.id = :parentId
                ORDER BY m.displayOrder ASC
            """)
    List<Menu> findChildMenusByRoleIds(@Param("parentId") Long parentId,
                                       @Param("roleIds") List<Long> roleIds);

    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("DELETE FROM MenuPermission mp WHERE mp.menu.id = :menuId")
    void deleteByMenuId(@Param("menuId") Long menuId);

    /**
     * Delete all permissions for a specific role
     */
    @Modifying
    @Query("DELETE FROM MenuPermission mp WHERE mp.role = :role")
    void deleteByRole(@Param("role") Role role);

    /**
     * Check if permission exists for menu and role
     */
    boolean existsByMenuAndRole(Menu menu, Role role);

}
