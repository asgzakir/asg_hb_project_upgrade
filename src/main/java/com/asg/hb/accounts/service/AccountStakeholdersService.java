package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountStakeholdersDTO;
import com.asg.hb.common.util.ApprovalStatus;
import com.asg.hb.accounts.model.AccountStakeholders;
import org.springframework.data.domain.Page;

import java.util.List;

public interface AccountStakeholdersService {
    List<AccountStakeholders> getAllCustomers();
    AccountStakeholders getCustomerById(Long id);
    AccountStakeholders saveCustomer(AccountStakeholders customer);
    void deleteCustomer(Long id);

    // DTO methods
    List<AccountStakeholdersDTO> getAllAccountStakeholdersDTO();
    AccountStakeholdersDTO getCustomerDTOById(Long id);
    AccountStakeholdersDTO createCustomer(AccountStakeholdersDTO customerDTO);
    AccountStakeholdersDTO updateCustomer(Long id, AccountStakeholdersDTO customerDTO);
    String generateNextCode(String partyType);
    List<AccountStakeholdersDTO> getCustomersByDivisionId(Long divisionId);
    List<AccountStakeholdersDTO> getCustomersByAreaId(Long areaId);
    List<AccountStakeholdersDTO> getCustomersByMarketId(Long marketId);
    List<AccountStakeholdersDTO> getCustomersByDistrictId(Long districtId);
    List<AccountStakeholdersDTO> getCustomersByUpazilaId(Long upazilaId);
    List<AccountStakeholdersDTO> getCustomersByThanaId(Long thanaId);
    List<AccountStakeholdersDTO> getCustomersByApprovedStatus(ApprovalStatus approvedStatus);

    // Pagination method
    Page<AccountStakeholdersDTO> getAllCustomersDTOPaginated(int page, int size);
    Page<AccountStakeholdersDTO> getAllCustomersDTOPaginatedType(List<String> businessPartyType,int page, int size);

    // Approval methods
    AccountStakeholdersDTO approveCustomer(Long id, Long approvedById);
    AccountStakeholdersDTO rejectCustomer(Long id);
}