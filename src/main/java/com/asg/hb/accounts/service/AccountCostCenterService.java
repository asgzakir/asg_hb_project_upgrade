package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountCostCenterDTO;
import com.asg.hb.accounts.model.AccountCostCenter;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AccountCostCenterService {
    List<AccountCostCenter> getAllAccountCostCenter();
    AccountCostCenter getAccountCostCenterById(Long id);
    AccountCostCenter saveAccountCostCenter(AccountCostCenter accountCostCenter);
    void deleteAccountCostCenter(Long id);

    // DTO methods
    List<AccountCostCenterDTO> getAllAccountCostCentersDTO();
    AccountCostCenterDTO getAccountCostCenterDTOById(Long id);
    AccountCostCenterDTO createAccountCostCenter(AccountCostCenterDTO accountCostCenterDTO);
    AccountCostCenterDTO updateAccountCostCenter(Long id, AccountCostCenterDTO accountCostCenterDTO);

    // Pagination method
    Page<AccountCostCenterDTO> getAllAccountCostCenterDTOPaginated(int page, int size);
}
