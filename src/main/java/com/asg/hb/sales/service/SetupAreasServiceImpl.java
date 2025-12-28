package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupAreasDTO;
import com.asg.hb.sales.model.SetupAreas;
import com.asg.hb.sales.model.SetupDivisions;
import com.asg.hb.sales.repository.SetupAreasRepository;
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
public class SetupAreasServiceImpl implements SetupAreasService {

    private final SetupAreasRepository areaRepository;
    private final SetupDivisionsRepository divisionRepository;

    @Override
    public List<SetupAreas> getAllSetupAreas() {
        return areaRepository.findAll();
    }

    @Override
    public SetupAreas getSetupAreasById(Long id) {
        return areaRepository.findById(id).orElse(null);
    }

    @Override
    public SetupAreas saveSetupAreas(SetupAreas area) {
        return areaRepository.save(area);
    }

    @Override
    public void deleteSetupAreas(Long id) {
        areaRepository.deleteById(id);
    }

    @Override
    public List<SetupAreasDTO> getAllSetupAreasDTO() {
        return areaRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<SetupAreasDTO> getAllSetupAreasDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<SetupAreas> areaPage = areaRepository.findAll(pageable);
        return areaPage.map(this::convertToDTO);
    }

    @Override
    public SetupAreasDTO getSetupAreasDTOById(Long id) {
        SetupAreas area = areaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Area not found with id: " + id));
        return convertToDTO(area);
    }

    @Override
    public SetupAreasDTO createSetupAreas(SetupAreasDTO areaDTO) {
        SetupAreas area = convertToEntity(areaDTO);
        SetupAreas savedArea = areaRepository.save(area);
        return convertToDTO(savedArea);
    }

    @Override
    public SetupAreasDTO updateSetupAreas(Long id, SetupAreasDTO areaDTO) {
        SetupAreas existingArea = areaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Area not found with id: " + id));

        SetupDivisions division = divisionRepository.findById(areaDTO.getDivisionId())
                .orElseThrow(() -> new RuntimeException("Division not found with id: " + areaDTO.getDivisionId()));

        existingArea.setCode(areaDTO.getCode());
        existingArea.setDivision(division);
        existingArea.setName(areaDTO.getName());
        existingArea.setNameBangla(areaDTO.getNameBangla());
        existingArea.setStatus(areaDTO.getStatus());

        SetupAreas updatedArea = areaRepository.save(existingArea);
        return convertToDTO(updatedArea);
    }

    @Override
    public List<SetupAreasDTO> getSetupAreasByDivisionId(Long divisionId) {
        return areaRepository.findByDivisionId(divisionId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Utility methods for conversion
    private SetupAreasDTO convertToDTO(SetupAreas area) {
        if (area == null) {
            return null;
        }
        return new SetupAreasDTO(
                area.getId(),
                area.getCode(),
                area.getDivision() != null ? area.getDivision().getId() : null,
                area.getDivision() != null ? area.getDivision().getName() : null,
                area.getName(),
                area.getNameBangla(),
                area.getStatus()
        );
    }

    private SetupAreas convertToEntity(SetupAreasDTO areaDTO) {
        if (areaDTO == null) {
            return null;
        }

        SetupDivisions division = divisionRepository.findById(areaDTO.getDivisionId())
                .orElseThrow(() -> new RuntimeException("Division not found with id: " + areaDTO.getDivisionId()));

        SetupAreas area = new SetupAreas();
        area.setId(areaDTO.getId());
        area.setCode(areaDTO.getCode());
        area.setDivision(division);
        area.setName(areaDTO.getName());
        area.setNameBangla(areaDTO.getNameBangla());
        area.setStatus(areaDTO.getStatus() != null ? areaDTO.getStatus() : true);
        return area;
    }
}