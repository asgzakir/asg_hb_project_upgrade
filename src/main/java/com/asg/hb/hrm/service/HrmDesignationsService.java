package com.asg.hb.hrm.service;

import com.asg.hb.hrm.dto.HrmDesignationsDTO;
import com.asg.hb.hrm.model.HrmDesignations;
import org.springframework.data.domain.Page;

import java.util.List;

public interface HrmDesignationsService {
    List<HrmDesignations> getAllHrmDesignations();
    HrmDesignations getHrmDesignationsById(Long id);
    HrmDesignations saveHrmDesignations(HrmDesignations hrmDesignations);
    void deleteHrmDesignations(Long id);

    // DTO methods
    List<HrmDesignationsDTO> getAllHrmDesignationsDTO();
    HrmDesignationsDTO getHrmDesignationsDTOById(Long id);
    HrmDesignationsDTO createHrmDesignations(HrmDesignationsDTO hrmDesignationsDTO);
    HrmDesignationsDTO updateHrmDesignations(Long id, HrmDesignationsDTO hrmDesignationsDTO);

    // Pagination method
    Page<HrmDesignationsDTO> getAllHrmDesignationsDTOPaginated(int page, int size);
}
