package com.asg.hb.hrm.service;

import com.asg.hb.hrm.dto.HrmDesignationsDTO;
import com.asg.hb.hrm.model.HrmDesignations;
import com.asg.hb.hrm.repository.HrmDesignationsRepository;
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
public class HrmDesignationsServiceImpl implements HrmDesignationsService {

    private final HrmDesignationsRepository hrmDesignationsRepository;

    @Override
    public List<HrmDesignations> getAllHrmDesignations() {
        return hrmDesignationsRepository.findAll();
    }

    @Override
    public HrmDesignations getHrmDesignationsById(Long id) {
        return hrmDesignationsRepository.findById(id).orElse(null);
    }

    @Override
    public HrmDesignations saveHrmDesignations(HrmDesignations hrmDesignations) {
        return hrmDesignationsRepository.save(hrmDesignations);
    }

    @Override
    public void deleteHrmDesignations(Long id) {
        hrmDesignationsRepository.deleteById(id);
    }

    @Override
    public List<HrmDesignationsDTO> getAllHrmDesignationsDTO() {
        return hrmDesignationsRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<HrmDesignationsDTO> getAllHrmDesignationsDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<HrmDesignations> hrmDesignationsPage = hrmDesignationsRepository.findAll(pageable);
        return hrmDesignationsPage.map(this::convertToDTO);
    }

    @Override
    public HrmDesignationsDTO getHrmDesignationsDTOById(Long id) {
        HrmDesignations hrmDesignations = hrmDesignationsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("HrmDesignations not found with id: " + id));
        return convertToDTO(hrmDesignations);
    }

    @Override
    @Transactional
    public HrmDesignationsDTO createHrmDesignations(HrmDesignationsDTO hrmDesignationsDTO) {
        HrmDesignations hrmDesignations = convertToEntity(hrmDesignationsDTO);
        // Generate unique code if not provided
        if (hrmDesignations.getCode() == null || hrmDesignations.getCode().isEmpty()) {
            hrmDesignations.setCode(generateNextCode());
        }
        HrmDesignations savedHrmDesignations = hrmDesignationsRepository.save(hrmDesignations);
        return convertToDTO(savedHrmDesignations);
    }

    @Override
    @Transactional
    public HrmDesignationsDTO updateHrmDesignations(Long id, HrmDesignationsDTO hrmDesignationsDTO) {
        HrmDesignations existingHrmDesignations = hrmDesignationsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("HrmDesignations not found with id: " + id));

        // Code should not be updated, so we keep the existing code
        // existingHrmDesignations.setCode(hrmDesignationsDTO.getCode());
        existingHrmDesignations.setName(hrmDesignationsDTO.getName());
        existingHrmDesignations.setRemarks(hrmDesignationsDTO.getRemarks());
        existingHrmDesignations.setNameBangla(hrmDesignationsDTO.getNameBangla());
        existingHrmDesignations.setStatus(hrmDesignationsDTO.getStatus());

        HrmDesignations updatedHrmDesignations = hrmDesignationsRepository.save(existingHrmDesignations);
        return convertToDTO(updatedHrmDesignations);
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
            List<String> codes = hrmDesignationsRepository.findAllCodes();

            return codes.stream()
                    .filter(code -> code.matches("^[0-9]+$"))
                    .map(Long::parseLong)
                    .max(Long::compareTo)
                    .orElse(0L);
    }

    // Utility methods for conversion
    private HrmDesignationsDTO convertToDTO(HrmDesignations hrmDesignations) {
        if (hrmDesignations == null) {
            return null;
        }
        HrmDesignationsDTO dto = new HrmDesignationsDTO();
        dto.setId(hrmDesignations.getId());
        dto.setCode(hrmDesignations.getCode());
        dto.setName(hrmDesignations.getName());
        dto.setRemarks(hrmDesignations.getRemarks());
        dto.setNameBangla(hrmDesignations.getNameBangla());
        dto.setStatus(hrmDesignations.getStatus());
        return dto;
    }

    private HrmDesignations convertToEntity(HrmDesignationsDTO hrmDesignationsDTO) {
        if (hrmDesignationsDTO == null) {
            return null;
        }

        HrmDesignations hrmDesignations = new HrmDesignations();
        hrmDesignations.setId(hrmDesignationsDTO.getId());
        hrmDesignations.setCode(hrmDesignationsDTO.getCode());
        hrmDesignations.setName(hrmDesignationsDTO.getName());
        hrmDesignations.setRemarks(hrmDesignationsDTO.getRemarks());
        hrmDesignations.setNameBangla(hrmDesignationsDTO.getNameBangla());
        hrmDesignations.setStatus(hrmDesignationsDTO.getStatus() != null ? hrmDesignationsDTO.getStatus() : true);
        return hrmDesignations;
    }
}