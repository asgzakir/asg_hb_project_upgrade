package com.asg.hb.hrm.service;

import com.asg.hb.hrm.dto.HrmEmployeesDTO;
import com.asg.hb.hrm.model.HrmEmployees;
import org.springframework.data.domain.Page;

import java.util.List;

public interface HrmEmployeesService {
    List<HrmEmployees> getAllHrmEmployees();
    HrmEmployees getHrmEmployeesById(Long id);
    HrmEmployees saveHrmEmployees(HrmEmployees hrmEmployees);
    void deleteHrmEmployees(Long id);

    // DTO methods
    List<HrmEmployeesDTO> getAllHrmEmployeesDTO();
    HrmEmployeesDTO getHrmEmployeesDTOById(Long id);
    HrmEmployeesDTO createHrmEmployees(HrmEmployeesDTO hrmEmployeesDTO);
    HrmEmployeesDTO updateHrmEmployees(Long id, HrmEmployeesDTO hrmEmployeesDTO);

    // Pagination method
    Page<HrmEmployeesDTO> getAllHrmEmployeesDTOPaginated(int page, int size);
}
