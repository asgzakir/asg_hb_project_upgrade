package com.asg.hb.hrm.service;

import com.asg.hb.hrm.dto.HrmDepartmentsDTO;
import com.asg.hb.hrm.model.HrmDepartments;
import com.asg.hb.hrm.repository.HrmDepartmentsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HrmDepartmentsServiceImpl implements HrmDepartmentsService {

    private final HrmDepartmentsRepository hrmDepartmentsRepository;

    @Override
    public List<HrmDepartments> getAllHrmDepartments() {
        return hrmDepartmentsRepository.findAll();
    }

    @Override
    public HrmDepartments getHrmDepartmentsById(Long id) {
        return hrmDepartmentsRepository.findById(id).orElse(null);
    }

    @Override
    public HrmDepartments saveHrmDepartments(HrmDepartments hrmDepartments) {
        return hrmDepartmentsRepository.save(hrmDepartments);
    }

    @Override
    public void deleteHrmDepartments(Long id) {
        hrmDepartmentsRepository.deleteById(id);
    }

    @Override
    public List<HrmDepartmentsDTO> getAllHrmDepartmentsDTO() {
        return hrmDepartmentsRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<HrmDepartmentsDTO> getAllHrmDepartmentsDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<HrmDepartments> hrmDepartmentsPage = hrmDepartmentsRepository.findAll(pageable);
        return hrmDepartmentsPage.map(this::convertToDTO);
    }

    @Override
    public HrmDepartmentsDTO getHrmDepartmentsDTOById(Long id) {
        HrmDepartments hrmDepartments = hrmDepartmentsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("HrmDepartments not found with id: " + id));
        return convertToDTO(hrmDepartments);
    }

    @Override
    @Transactional
    public HrmDepartmentsDTO createHrmDepartments(HrmDepartmentsDTO hrmDepartmentsDTO) {
        HrmDepartments hrmDepartments = convertToEntity(hrmDepartmentsDTO);
        // Generate unique code if not provided
        if (hrmDepartments.getCode() == null || hrmDepartments.getCode().isEmpty()) {
            hrmDepartments.setCode(generateNextCode());
        }
        HrmDepartments savedHrmDepartments = hrmDepartmentsRepository.save(hrmDepartments);
        return convertToDTO(savedHrmDepartments);
    }

    @Override
    @Transactional
    public HrmDepartmentsDTO updateHrmDepartments(Long id, HrmDepartmentsDTO hrmDepartmentsDTO) {
        HrmDepartments existingHrmDepartments = hrmDepartmentsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("HrmDepartments not found with id: " + id));

        // Code should not be updated, so we keep the existing code
        // existingHrmDepartments.setCode(hrmDepartmentsDTO.getCode());
        existingHrmDepartments.setName(hrmDepartmentsDTO.getName());
        existingHrmDepartments.setRemarks(hrmDepartmentsDTO.getRemarks());
        existingHrmDepartments.setNameBangla(hrmDepartmentsDTO.getNameBangla());
        existingHrmDepartments.setStatus(hrmDepartmentsDTO.getStatus());

        HrmDepartments updatedHrmDepartments = hrmDepartmentsRepository.save(existingHrmDepartments);
        return convertToDTO(updatedHrmDepartments);
    }

    /**
     * Generate next unique code
     */
    private String generateNextCode() {
        Long maxCode = findMaxNumericCode();
        long nextCode = (maxCode==0) ? 1000000L : maxCode + 1;
        return String.valueOf(nextCode);
    }

    public Long findMaxNumericCode() {
            List<String> codes = hrmDepartmentsRepository.findAllCodes();

            return codes.stream()
                    .filter(code -> code.matches("^[0-9]+$"))
                    .map(Long::parseLong)
                    .max(Long::compareTo)
                    .orElse(0L);
    }

    // Utility methods for conversion
    private HrmDepartmentsDTO convertToDTO(HrmDepartments hrmDepartments) {
        if (hrmDepartments == null) {
            return null;
        }
        HrmDepartmentsDTO dto = new HrmDepartmentsDTO();
        dto.setId(hrmDepartments.getId());
        dto.setCode(hrmDepartments.getCode());
        dto.setName(hrmDepartments.getName());
        dto.setRemarks(hrmDepartments.getRemarks());
        dto.setNameBangla(hrmDepartments.getNameBangla());
        dto.setStatus(hrmDepartments.getStatus());
        return dto;
    }

    private HrmDepartments convertToEntity(HrmDepartmentsDTO hrmDepartmentsDTO) {
        if (hrmDepartmentsDTO == null) {
            return null;
        }

        HrmDepartments hrmDepartments = new HrmDepartments();
        hrmDepartments.setId(hrmDepartmentsDTO.getId());
        hrmDepartments.setCode(hrmDepartmentsDTO.getCode());
        hrmDepartments.setName(hrmDepartmentsDTO.getName());
        hrmDepartments.setRemarks(hrmDepartmentsDTO.getRemarks());
        hrmDepartments.setNameBangla(hrmDepartmentsDTO.getNameBangla());
        hrmDepartments.setStatus(hrmDepartmentsDTO.getStatus() != null ? hrmDepartmentsDTO.getStatus() : true);
        return hrmDepartments;
    }
}