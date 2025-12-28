package com.asg.hb.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserMenuDTO {
    private Long id;
    private String name;
    private String url;
    private String icon;
    private boolean canView;
    private boolean canCreate;
    private boolean canEdit;
    private boolean canDelete;
    private boolean active;
    private List<UserMenuDTO> children = new ArrayList<>();
}