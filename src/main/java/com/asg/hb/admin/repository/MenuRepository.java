package com.asg.hb.admin.repository;

import com.asg.hb.admin.model.Menu;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MenuRepository extends JpaRepository<Menu, Long> {

    // 🔹 Find all top-level (parent) menus
    List<Menu> findByParentIsNullOrderByDisplayOrder();

    // 🔹 Find child menus by parent menu
    List<Menu> findByParentOrderByDisplayOrder(Menu parent);

    // 🔹 Find active menus
    List<Menu> findByActiveTrue();

    // =========================================================
    // 🔹 ROLE-BASED MENU QUERIES (NEW)
    // =========================================================

    @Query("""
        SELECT DISTINCT m
        FROM Menu m
        JOIN MenuPermission mp ON mp.menu = m
        WHERE mp.role.id IN :roleIds
          AND mp.canView = true
          AND m.active = true
          AND (m.parent IS NULL OR m.parent.id IS NULL)
        ORDER BY m.displayOrder ASC
    """)
    List<Menu> findMenusByRoleIds(@Param("roleIds") List<Long> roleIds);

    @Query("""
        SELECT DISTINCT m
        FROM Menu m
        JOIN MenuPermission mp ON mp.menu = m
        WHERE mp.role.id IN :roleIds
          AND mp.canView = true
          AND m.active = true
          AND m.parent.id = :parentId
        ORDER BY m.displayOrder ASC
    """)
    List<Menu> findChildMenusByRoleIds(@Param("parentId") Long parentId,
                                       @Param("roleIds") List<Long> roleIds);

    @Modifying
    @Transactional
    @Query("UPDATE Menu m SET m.parent = NULL WHERE m.parent.id = :parentId")
    void detachChildren(@Param("parentId") Long parentId);

    Optional<Menu> findByUrl(String url);

}
