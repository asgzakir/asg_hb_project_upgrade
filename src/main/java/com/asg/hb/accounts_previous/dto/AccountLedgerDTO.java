package com.asg.hb.accounts_previous.dto;

import com.asg.hb.common.util.ApprovalStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountLedgerDTO {
    private Long id;
    private String code;
    private Long ledgerTypeId;
    private String ledgerTypeName;
    private Long groupId;
    private String groupName;
    private Long subGroupId;
    private String subGroupName;
    private String name;
    private String nameBangla;
    private ApprovalStatus approvedStatus;
    private LocalDateTime approvedDate;
    private Long approvedById;
    private String approvedByName;
    private Boolean status;
}