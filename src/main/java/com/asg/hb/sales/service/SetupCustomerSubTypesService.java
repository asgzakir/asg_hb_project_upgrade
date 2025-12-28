package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupCustomerSubTypesDTO;
import com.asg.hb.sales.model.SetupCustomerSubTypes;
import org.springframework.data.domain.Page;

import java.util.List;

public interface SetupCustomerSubTypesService {
    List<SetupCustomerSubTypes> getAllSetupCustomerSubTypes();
    SetupCustomerSubTypes getSetupCustomerSubTypesById(Long id);
    SetupCustomerSubTypes saveSetupCustomerSubTypes(SetupCustomerSubTypes entity);
    void deleteSetupCustomerSubTypes(Long id);

    /* DTO */
    List<SetupCustomerSubTypesDTO> getAllSetupCustomerSubTypesDTO();
    SetupCustomerSubTypesDTO getSetupCustomerSubTypesDTOById(Long id);
    SetupCustomerSubTypesDTO createSetupCustomerSubTypes(SetupCustomerSubTypesDTO dto);
    SetupCustomerSubTypesDTO updateSetupCustomerSubTypes(Long id, SetupCustomerSubTypesDTO dto);

    /* Pagination */
    Page<SetupCustomerSubTypesDTO> getAllSetupCustomerSubTypesDTOPaginated(int page, int size);

    List<SetupCustomerSubTypesDTO> getActiveSetupCustomerSubTypesByCustomerTypeId(Long customerTypeId);

    List<SetupCustomerSubTypesDTO> getActiveSetupCustomerSubTypesDTO();
}