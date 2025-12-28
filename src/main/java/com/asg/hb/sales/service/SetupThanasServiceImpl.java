package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupThanasDTO;
import com.asg.hb.sales.model.SetupThanas;
import com.asg.hb.sales.model.SetupDivisions;
import com.asg.hb.sales.model.SetupDistricts;
import com.asg.hb.sales.model.SetupUpazilas;
import com.asg.hb.sales.repository.SetupThanasRepository;
import com.asg.hb.sales.repository.SetupDivisionsRepository;
import com.asg.hb.sales.repository.SetupDistrictsRepository;
import com.asg.hb.sales.repository.SetupUpazilasRepository;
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
public class SetupThanasServiceImpl implements SetupThanasService {

    private final SetupThanasRepository thanaRepository;
    private final SetupDivisionsRepository divisionRepository;
    private final SetupDistrictsRepository districtRepository;
    private final SetupUpazilasRepository upazilaRepository;

    @Override
    public List<SetupThanas> getAllSetupThanas() {
        return thanaRepository.findAll();
    }

    @Override
    public SetupThanas getSetupThanasById(Long id) {
        return thanaRepository.findById(id).orElse(null);
    }

    @Override
    public SetupThanas saveSetupThanas(SetupThanas thana) {
        return thanaRepository.save(thana);
    }

    @Override
    public void deleteSetupThanas(Long id) {
        thanaRepository.deleteById(id);
    }

    @Override
    public List<SetupThanasDTO> getAllSetupThanasDTO() {
        return thanaRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<SetupThanasDTO> getAllSetupThanasDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<SetupThanas> thanaPage = thanaRepository.findAll(pageable);
        return thanaPage.map(this::convertToDTO);
    }

    @Override
    public SetupThanasDTO getSetupThanasDTOById(Long id) {
        SetupThanas thana = thanaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Thana not found with id: " + id));
        return convertToDTO(thana);
    }

    @Override
    public SetupThanasDTO createSetupThanas(SetupThanasDTO thanaDTO) {
        SetupThanas thana = convertToEntity(thanaDTO);
        SetupThanas savedThana = thanaRepository.save(thana);
        return convertToDTO(savedThana);
    }

    @Override
    public SetupThanasDTO updateSetupThanas(Long id, SetupThanasDTO thanaDTO) {
        SetupThanas existingThana = thanaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Thana not found with id: " + id));

        SetupDivisions division = divisionRepository.findById(thanaDTO.getDivisionId())
                .orElseThrow(() -> new RuntimeException("Division not found with id: " + thanaDTO.getDivisionId()));

        SetupDistricts district = districtRepository.findById(thanaDTO.getDistrictId())
                .orElseThrow(() -> new RuntimeException("District not found with id: " + thanaDTO.getDistrictId()));

        SetupUpazilas upazila = upazilaRepository.findById(thanaDTO.getUpazilaId())
                .orElseThrow(() -> new RuntimeException("Upazila not found with id: " + thanaDTO.getUpazilaId()));

        existingThana.setCode(thanaDTO.getCode());
        existingThana.setDivision(division);
        existingThana.setDistrict(district);
        existingThana.setUpazila(upazila);
        existingThana.setName(thanaDTO.getName());
        existingThana.setNameBangla(thanaDTO.getNameBangla());
        existingThana.setStatus(thanaDTO.getStatus());

        SetupThanas updatedThana = thanaRepository.save(existingThana);
        return convertToDTO(updatedThana);
    }

    @Override
    public List<SetupThanasDTO> getSetupThanasByDivisionId(Long divisionId) {
        return thanaRepository.findByDivisionId(divisionId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<SetupThanasDTO> getSetupThanasByDistrictId(Long districtId) {
        return thanaRepository.findByDistrictId(districtId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<SetupThanasDTO> getSetupThanasByUpazilaId(Long upazilaId) {
        return thanaRepository.findByUpazilaId(upazilaId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Utility methods for conversion
    private SetupThanasDTO convertToDTO(SetupThanas thana) {
        if (thana == null) {
            return null;
        }
        return new SetupThanasDTO(
                thana.getId(),
                thana.getCode(),
                thana.getDivision() != null ? thana.getDivision().getId() : null,
                thana.getDivision() != null ? thana.getDivision().getName() : null,
                thana.getDistrict() != null ? thana.getDistrict().getId() : null,
                thana.getDistrict() != null ? thana.getDistrict().getName() : null,
                thana.getUpazila() != null ? thana.getUpazila().getId() : null,
                thana.getUpazila() != null ? thana.getUpazila().getName() : null,
                thana.getName(),
                thana.getNameBangla(),
                thana.getStatus()
        );
    }

    private SetupThanas convertToEntity(SetupThanasDTO thanaDTO) {
        if (thanaDTO == null) {
            return null;
        }

        SetupDivisions division = divisionRepository.findById(thanaDTO.getDivisionId())
                .orElseThrow(() -> new RuntimeException("Division not found with id: " + thanaDTO.getDivisionId()));

        SetupDistricts district = districtRepository.findById(thanaDTO.getDistrictId())
                .orElseThrow(() -> new RuntimeException("District not found with id: " + thanaDTO.getDistrictId()));

        SetupUpazilas upazila = upazilaRepository.findById(thanaDTO.getUpazilaId())
                .orElseThrow(() -> new RuntimeException("Upazila not found with id: " + thanaDTO.getUpazilaId()));

        SetupThanas thana = new SetupThanas();
        thana.setId(thanaDTO.getId());
        thana.setCode(thanaDTO.getCode());
        thana.setDivision(division);
        thana.setDistrict(district);
        thana.setUpazila(upazila);
        thana.setName(thanaDTO.getName());
        thana.setNameBangla(thanaDTO.getNameBangla());
        thana.setStatus(thanaDTO.getStatus() != null ? thanaDTO.getStatus() : true);
        return thana;
    }
}