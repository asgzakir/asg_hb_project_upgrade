package com.asg.hb.admin.service;

import com.asg.hb.admin.dto.RoleDTO;
import com.asg.hb.admin.model.Role;
import org.springframework.data.domain.Page;

import java.util.List;

public interface RoleService {
    List<Role> getAllRoles();
    Role getRoleById(Long id);
    Role saveRole(Role role);
    void deleteRole(Long id);

    // DTO methods
    List<RoleDTO> getAllRolesDTO();
    RoleDTO getRoleDTOById(Long id);
    RoleDTO createRole(RoleDTO roleDTO);
    RoleDTO updateRole(Long id, RoleDTO roleDTO);

    // NEW: Paginated DTO method
    Page<RoleDTO> getAllRolesDTOPaginated(int page, int size);
}