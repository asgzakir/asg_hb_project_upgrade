package com.asg.hb.admin.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleMenuAssignmentDTO {

    private Long menuId;
    private String menuName;
    private String menuUrl;
    private String menuIcon;
    private int level; // 0 = parent, 1 = child, 2 = grandchild

    private boolean assigned;
    private boolean canView;
    private boolean canCreate;
    private boolean canEdit;
    private boolean canDelete;

    private boolean hasChildren;
    private List<RoleMenuAssignmentDTO> children = new ArrayList<>();
}