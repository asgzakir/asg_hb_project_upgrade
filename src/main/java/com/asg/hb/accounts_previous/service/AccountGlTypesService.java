package com.asg.hb.accounts_previous.service;

import com.asg.hb.accounts_previous.dto.AccountGlTypeDTO;
import com.asg.hb.accounts_previous.model.AccountGlTypes;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AccountGlTypesService {
    List<AccountGlTypes> getAllAccountGlTypes();
    AccountGlTypes getAccountGlTypesById(Long id);
    AccountGlTypes saveAccountGlTypes(AccountGlTypes glType);
    void deleteAccountGlTypes(Long id);

    // DTO methods
    List<AccountGlTypeDTO> getAllAccountGlTypesDTO();
    AccountGlTypeDTO getAccountGlTypesDTOById(Long id);
    AccountGlTypeDTO createAccountGlTypes(AccountGlTypeDTO glTypeDTO);
    AccountGlTypeDTO updateAccountGlTypes(Long id, AccountGlTypeDTO glTypeDTO);

    // Pagination method
    Page<AccountGlTypeDTO> getAllAccountGlTypesDTOPaginated(int page, int size);
}