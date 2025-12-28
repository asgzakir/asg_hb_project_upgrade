package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountSubsidiaryDTO;
import com.asg.hb.accounts.model.AccountSubsidiary;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AccountSubsidiaryService {
    List<AccountSubsidiary> getAllAccountSubsidiary();
    AccountSubsidiary getAccountSubsidiaryById(Long id);
    AccountSubsidiary saveAccountSubsidiary(AccountSubsidiary accountSubsidiary);
    void deleteAccountSubsidiary(Long id);

    // DTO methods
    List<AccountSubsidiaryDTO> getAllAccountSubsidiaryDTO();
    AccountSubsidiaryDTO getAccountSubsidiaryDTOById(Long id);
    AccountSubsidiaryDTO createAccountSubsidiary(AccountSubsidiaryDTO accountSubsidiaryDTO);
    AccountSubsidiaryDTO updateAccountSubsidiary(Long id, AccountSubsidiaryDTO accountSubsidiaryDTO);

    // Pagination method
    Page<AccountSubsidiaryDTO> getAllAccountSubsidiaryDTOPaginated(int page, int size);
}
