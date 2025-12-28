package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupDistrictsDTO;
import com.asg.hb.sales.model.SetupDistricts;
import org.springframework.data.domain.Page;

import java.util.List;

public interface SetupDistrictsService {
    List<SetupDistricts> getAllDistricts();
    SetupDistricts getDistrictById(Long id);
    SetupDistricts saveDistrict(SetupDistricts district);
    void deleteDistrict(Long id);

    // DTO methods
    List<SetupDistrictsDTO> getAllSetupDistrictsDTO();
    SetupDistrictsDTO getDistrictDTOById(Long id);
    SetupDistrictsDTO createDistrict(SetupDistrictsDTO districtDTO);
    SetupDistrictsDTO updateDistrict(Long id, SetupDistrictsDTO districtDTO);
    List<SetupDistrictsDTO> getDistrictsByDivisionId(Long divisionId);

    // Pagination method
    Page<SetupDistrictsDTO> getAllDistrictsDTOPaginated(int page, int size);
}