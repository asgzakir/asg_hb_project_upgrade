package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupThanasDTO;
import com.asg.hb.sales.model.SetupThanas;
import org.springframework.data.domain.Page;

import java.util.List;

public interface SetupThanasService {
    List<SetupThanas> getAllSetupThanas();
    SetupThanas getSetupThanasById(Long id);
    SetupThanas saveSetupThanas(SetupThanas thana);
    void deleteSetupThanas(Long id);

    // DTO methods
    List<SetupThanasDTO> getAllSetupThanasDTO();
    SetupThanasDTO getSetupThanasDTOById(Long id);
    SetupThanasDTO createSetupThanas(SetupThanasDTO thanaDTO);
    SetupThanasDTO updateSetupThanas(Long id, SetupThanasDTO thanaDTO);
    List<SetupThanasDTO> getSetupThanasByDivisionId(Long divisionId);
    List<SetupThanasDTO> getSetupThanasByDistrictId(Long districtId);
    List<SetupThanasDTO> getSetupThanasByUpazilaId(Long upazilaId);

    // Pagination method
    Page<SetupThanasDTO> getAllSetupThanasDTOPaginated(int page, int size);
}