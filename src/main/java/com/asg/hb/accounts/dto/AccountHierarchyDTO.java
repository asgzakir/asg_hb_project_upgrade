package com.asg.hb.accounts.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountHierarchyDTO {
    private Long level1Id;
    private String level1Code;
    private String level1Name;

    private Long level2Id;
    private String level2Code;
    private String level2Name;

    private Long level3Id;
    private String level3Code;
    private String level3Name;

    private Long level4Id;
    private String level4Code;
    private String level4Name;

    private Long level5Id;
    private String level5Code;
    private String level5Name;
}