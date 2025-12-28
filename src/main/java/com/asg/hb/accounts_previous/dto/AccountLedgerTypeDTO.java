package com.asg.hb.accounts_previous.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountLedgerTypeDTO {
    private Long id;
    private String code;
    private String name;
    private String nameBangla;
    private Boolean status;
}