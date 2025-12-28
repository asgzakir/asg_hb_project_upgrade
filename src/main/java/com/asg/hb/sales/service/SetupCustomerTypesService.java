package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupCustomerTypesDTO;
import com.asg.hb.sales.model.SetupCustomerTypes;
import org.springframework.data.domain.Page;

import java.util.List;

public interface SetupCustomerTypesService {
    List<SetupCustomerTypes> getAllSetupCustomerTypes();
    SetupCustomerTypes getSetupCustomerTypesById(Long id);
    SetupCustomerTypes saveSetupCustomerTypes(SetupCustomerTypes customerType);
    void deleteSetupCustomerTypes(Long id);

    // DTO methods
    List<SetupCustomerTypesDTO> getAllSetupCustomerTypesDTO();
    SetupCustomerTypesDTO getSetupCustomerTypesDTOById(Long id);
    SetupCustomerTypesDTO createSetupCustomerTypes(SetupCustomerTypesDTO customerTypeDTO);
    SetupCustomerTypesDTO updateSetupCustomerTypes(Long id, SetupCustomerTypesDTO customerTypeDTO);

    // Pagination method
    Page<SetupCustomerTypesDTO> getAllSetupCustomerTypesDTOPaginated(int page, int size);

    Object getActiveSetupCustomerTypesDTO();
}
