package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupDivisionsDTO;
import com.asg.hb.sales.model.SetupDivisions;
import org.springframework.data.domain.Page;

import java.util.List;

public interface SetupDivisionsService {
    List<SetupDivisions> getAllDivisions();
    SetupDivisions getDivisionById(Long id);
    SetupDivisions saveDivision(SetupDivisions division);
    void deleteDivision(Long id);

    // DTO methods
    List<SetupDivisionsDTO> getAllSetupDivisionsDTO();
    SetupDivisionsDTO getDivisionDTOById(Long id);
    SetupDivisionsDTO createDivision(SetupDivisionsDTO divisionDTO);
    SetupDivisionsDTO updateDivision(Long id, SetupDivisionsDTO divisionDTO);

    // Pagination method
    Page<SetupDivisionsDTO> getAllDivisionsDTOPaginated(int page, int size);
}