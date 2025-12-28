package com.asg.hb.accounts_previous.dto;

import com.asg.hb.common.util.ApprovalStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountSubLedgerDTO {
    private Long id;
    private String code;
    private Long ledgerTypeId;
    private String ledgerTypeName;
    private Long glTypeId;
    private String glTypeName;
    private Long groupId;
    private String groupName;
    private Long subGroupId;
    private String subGroupName;
    private Long ledgerId;
    private String ledgerName;
    private String name;
    private String nameBangla;
    private Long customerId;
    private String customerName;
    private Long divisionId;
    private String divisionName;
    private Long areaId;
    private String areaName;
    private Long marketId;
    private String marketName;
    private ApprovalStatus approvedStatus;
    private LocalDateTime approvedDate;
    private Long approvedById;
    private String approvedByName;
    private Boolean status;
    private String type;
    private String catCode;
    private String subCatCode;
    private String totalTrnQty;
}