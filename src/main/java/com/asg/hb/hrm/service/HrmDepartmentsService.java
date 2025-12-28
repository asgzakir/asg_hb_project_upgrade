package com.asg.hb.hrm.service;

import com.asg.hb.hrm.dto.HrmDepartmentsDTO;
import com.asg.hb.hrm.model.HrmDepartments;
import org.springframework.data.domain.Page;

import java.util.List;

public interface HrmDepartmentsService {
    List<HrmDepartments> getAllHrmDepartments();
    HrmDepartments getHrmDepartmentsById(Long id);
    HrmDepartments saveHrmDepartments(HrmDepartments hrmDepartments);
    void deleteHrmDepartments(Long id);

    // DTO methods
    List<HrmDepartmentsDTO> getAllHrmDepartmentsDTO();
    HrmDepartmentsDTO getHrmDepartmentsDTOById(Long id);
    HrmDepartmentsDTO createHrmDepartments(HrmDepartmentsDTO hrmDepartmentsDTO);
    HrmDepartmentsDTO updateHrmDepartments(Long id, HrmDepartmentsDTO hrmDepartmentsDTO);

    // Pagination method
    Page<HrmDepartmentsDTO> getAllHrmDepartmentsDTOPaginated(int page, int size);
}
