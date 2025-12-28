package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountPolicyDTO;
import com.asg.hb.accounts.model.AccountPolicy;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AccountPolicyService {
    List<AccountPolicy> getAllAccountPolicies();
    AccountPolicy getAccountPolicyById(Long id);
    AccountPolicy saveAccountPolicy(AccountPolicy accountPolicy);
    void deleteAccountPolicy(Long id);

    // DTO methods
    List<AccountPolicyDTO> getAllAccountPolicyDTO();
    AccountPolicyDTO getAccountPolicyDTOById(Long id);
    AccountPolicyDTO createAccountPolicy(AccountPolicyDTO accountPolicyDTO);
    AccountPolicyDTO updateAccountPolicy(Long id, AccountPolicyDTO accountPolicyDTO);

    // Pagination method
    Page<AccountPolicyDTO> getAllAccountPolicyDTOPaginated(int page, int size);

    boolean isVoucherTypeExists(String voucherType);
}