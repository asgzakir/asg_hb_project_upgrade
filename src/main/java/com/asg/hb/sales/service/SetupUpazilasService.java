package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupUpazilasDTO;
import com.asg.hb.sales.model.SetupUpazilas;
import org.springframework.data.domain.Page;

import java.util.List;

public interface SetupUpazilasService {
    List<SetupUpazilas> getAllSetupUpazilas();
    SetupUpazilas getSetupUpazilasById(Long id);
    SetupUpazilas saveSetupUpazilas(SetupUpazilas upazila);
    void deleteSetupUpazilas(Long id);

    // DTO methods
    List<SetupUpazilasDTO> getAllSetupUpazilasDTO();
    SetupUpazilasDTO getSetupUpazilasDTOById(Long id);
    SetupUpazilasDTO createSetupUpazilas(SetupUpazilasDTO upazilaDTO);
    SetupUpazilasDTO updateSetupUpazilas(Long id, SetupUpazilasDTO upazilaDTO);
    List<SetupUpazilasDTO> getSetupUpazilasByDivisionId(Long divisionId);
    List<SetupUpazilasDTO> getSetupUpazilasByDistrictId(Long districtId);

    // Pagination method
    Page<SetupUpazilasDTO> getAllSetupUpazilasDTOPaginated(int page, int size);
}