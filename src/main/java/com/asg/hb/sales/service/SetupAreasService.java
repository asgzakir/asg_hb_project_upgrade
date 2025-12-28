package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupAreasDTO;
import com.asg.hb.sales.model.SetupAreas;
import org.springframework.data.domain.Page;

import java.util.List;

public interface SetupAreasService {
    List<SetupAreas> getAllSetupAreas();
    SetupAreas getSetupAreasById(Long id);
    SetupAreas saveSetupAreas(SetupAreas area);
    void deleteSetupAreas(Long id);

    // DTO methods
    List<SetupAreasDTO> getAllSetupAreasDTO();
    SetupAreasDTO getSetupAreasDTOById(Long id);
    SetupAreasDTO createSetupAreas(SetupAreasDTO areaDTO);
    SetupAreasDTO updateSetupAreas(Long id, SetupAreasDTO areaDTO);
    List<SetupAreasDTO> getSetupAreasByDivisionId(Long divisionId);

    // Pagination method
    Page<SetupAreasDTO> getAllSetupAreasDTOPaginated(int page, int size);
}