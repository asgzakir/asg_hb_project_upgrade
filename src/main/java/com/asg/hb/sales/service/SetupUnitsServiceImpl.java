package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupUnitsDTO;
import com.asg.hb.sales.model.SetupUnits;
import com.asg.hb.sales.repository.SetupUnitsRepository;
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
public class SetupUnitsServiceImpl implements SetupUnitsService {

    private final SetupUnitsRepository setupUnitsRepository;

    @Override
    public List<SetupUnits> getAllSetupUnits() {
        return setupUnitsRepository.findAll();
    }

    @Override
    public SetupUnits getSetupUnitsById(Long id) {
        return setupUnitsRepository.findById(id).orElse(null);
    }

    @Override
    public SetupUnits saveSetupUnits(SetupUnits setupUnits) {
        return setupUnitsRepository.save(setupUnits);
    }

    @Override
    public void deleteSetupUnits(Long id) {
        setupUnitsRepository.deleteById(id);
    }

    @Override
    public List<SetupUnitsDTO> getAllSetupUnitsDTO() {
        return setupUnitsRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<SetupUnitsDTO> getAllSetupUnitsDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<SetupUnits> setupUnitsPage = setupUnitsRepository.findAll(pageable);
        return setupUnitsPage.map(this::convertToDTO);
    }

    @Override
    public SetupUnitsDTO getSetupUnitsDTOById(Long id) {
        SetupUnits setupUnits = setupUnitsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SetupUnits not found with id: " + id));
        return convertToDTO(setupUnits);
    }

    @Override
    @Transactional
    public SetupUnitsDTO createSetupUnits(SetupUnitsDTO setupUnitsDTO) {
        SetupUnits setupUnits = convertToEntity(setupUnitsDTO);
        // Generate unique code if not provided
        if (setupUnits.getCode() == null || setupUnits.getCode().isEmpty()) {
            setupUnits.setCode(generateNextCode());
        }
        SetupUnits savedSetupUnits = setupUnitsRepository.save(setupUnits);
        return convertToDTO(savedSetupUnits);
    }

    @Override
    @Transactional
    public SetupUnitsDTO updateSetupUnits(Long id, SetupUnitsDTO setupUnitsDTO) {
        SetupUnits existingSetupUnits = setupUnitsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SetupUnits not found with id: " + id));

        // Code should not be updated, so we keep the existing code
        // existingSetupUnits.setCode(setupUnitsDTO.getCode());
        existingSetupUnits.setName(setupUnitsDTO.getName());
        existingSetupUnits.setNameBangla(setupUnitsDTO.getNameBangla());
        existingSetupUnits.setRemarks(setupUnitsDTO.getRemarks());
        existingSetupUnits.setStatus(setupUnitsDTO.getStatus());

        SetupUnits updatedSetupUnits = setupUnitsRepository.save(existingSetupUnits);
        return convertToDTO(updatedSetupUnits);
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
            List<String> codes = setupUnitsRepository.findAllCodes();

            return codes.stream()
                    .filter(code -> code.matches("^[0-9]+$"))
                    .map(Long::parseLong)
                    .max(Long::compareTo)
                    .orElse(0L);
    }

    // Utility methods for conversion
    private SetupUnitsDTO convertToDTO(SetupUnits setupUnits) {
        if (setupUnits == null) {
            return null;
        }
        SetupUnitsDTO dto = new SetupUnitsDTO();
        dto.setId(setupUnits.getId());
        dto.setCode(setupUnits.getCode());
        dto.setName(setupUnits.getName());
        dto.setNameBangla(setupUnits.getNameBangla());
        dto.setRemarks(setupUnits.getRemarks());
        dto.setStatus(setupUnits.getStatus());
        return dto;
    }

    private SetupUnits convertToEntity(SetupUnitsDTO setupUnitsDTO) {
        if (setupUnitsDTO == null) {
            return null;
        }

        SetupUnits setupUnits = new SetupUnits();
        setupUnits.setId(setupUnitsDTO.getId());
        setupUnits.setCode(setupUnitsDTO.getCode());
        setupUnits.setName(setupUnitsDTO.getName());
        setupUnits.setNameBangla(setupUnitsDTO.getNameBangla());
        setupUnits.setRemarks(setupUnitsDTO.getRemarks());
        setupUnits.setStatus(setupUnitsDTO.getStatus() != null ? setupUnitsDTO.getStatus() : true);
        return setupUnits;
    }
}