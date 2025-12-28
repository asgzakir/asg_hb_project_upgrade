package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupDivisionsDTO;
import com.asg.hb.sales.model.SetupDivisions;
import com.asg.hb.sales.repository.SetupDivisionsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SetupDivisionsServiceImpl implements SetupDivisionsService {

    private final SetupDivisionsRepository divisionRepository;

    @Override
    public List<SetupDivisions> getAllDivisions() {
        return divisionRepository.findAll();
    }

    @Override
    public SetupDivisions getDivisionById(Long id) {
        return divisionRepository.findById(id).orElse(null);
    }

    @Override
    public SetupDivisions saveDivision(SetupDivisions division) {
        return divisionRepository.save(division);
    }

    @Override
    public void deleteDivision(Long id) {
        divisionRepository.deleteById(id);
    }

    // DTO methods Sort.by(Sort.Direction.ASC, "name")
    @Override
    public List<SetupDivisionsDTO> getAllSetupDivisionsDTO() {
        return divisionRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<SetupDivisionsDTO> getAllDivisionsDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<SetupDivisions> divisionPage = divisionRepository.findAll(pageable);
        return divisionPage.map(this::convertToDTO);
    }

    @Override
    public SetupDivisionsDTO getDivisionDTOById(Long id) {
        SetupDivisions division = divisionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Division not found with id: " + id));
        return convertToDTO(division);
    }

    @Override
    public SetupDivisionsDTO createDivision(SetupDivisionsDTO divisionDTO) {
        SetupDivisions division = convertToEntity(divisionDTO);
        SetupDivisions savedDivision = divisionRepository.save(division);
        return convertToDTO(savedDivision);
    }

    @Override
    public SetupDivisionsDTO updateDivision(Long id, SetupDivisionsDTO divisionDTO) {
        SetupDivisions existingDivision = divisionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Division not found with id: " + id));

        existingDivision.setCode(divisionDTO.getCode());
        existingDivision.setName(divisionDTO.getName());
        existingDivision.setNameBangla(divisionDTO.getNameBangla());
        existingDivision.setStatus(divisionDTO.getStatus());

        SetupDivisions updatedDivision = divisionRepository.save(existingDivision);
        return convertToDTO(updatedDivision);
    }

    // Utility methods for conversion
    private SetupDivisionsDTO convertToDTO(SetupDivisions division) {
        if (division == null) {
            return null;
        }
        return new SetupDivisionsDTO(
                division.getId(),
                division.getCode(),
                division.getName(),
                division.getNameBangla(),
                division.getStatus()
        );
    }

    private SetupDivisions convertToEntity(SetupDivisionsDTO divisionDTO) {
        if (divisionDTO == null) {
            return null;
        }
        SetupDivisions division = new SetupDivisions();
        division.setId(divisionDTO.getId());
        division.setCode(divisionDTO.getCode());
        division.setName(divisionDTO.getName());
        division.setNameBangla(divisionDTO.getNameBangla());
        division.setStatus(divisionDTO.getStatus() != null ? divisionDTO.getStatus() : true);
        return division;
    }
}