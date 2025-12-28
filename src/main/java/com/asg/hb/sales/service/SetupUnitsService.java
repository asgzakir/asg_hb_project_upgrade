package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupUnitsDTO;
import com.asg.hb.sales.model.SetupUnits;
import org.springframework.data.domain.Page;

import java.util.List;

public interface SetupUnitsService {
    List<SetupUnits> getAllSetupUnits();
    SetupUnits getSetupUnitsById(Long id);
    SetupUnits saveSetupUnits(SetupUnits setupUnits);
    void deleteSetupUnits(Long id);

    // DTO methods
    List<SetupUnitsDTO> getAllSetupUnitsDTO();
    SetupUnitsDTO getSetupUnitsDTOById(Long id);
    SetupUnitsDTO createSetupUnits(SetupUnitsDTO setupUnitsDTO);
    SetupUnitsDTO updateSetupUnits(Long id, SetupUnitsDTO setupUnitsDTO);

    // Pagination method
    Page<SetupUnitsDTO> getAllSetupUnitsDTOPaginated(int page, int size);
}
