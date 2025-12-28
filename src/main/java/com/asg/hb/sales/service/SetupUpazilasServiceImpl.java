package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupUpazilasDTO;
import com.asg.hb.sales.model.SetupUpazilas;
import com.asg.hb.sales.model.SetupDivisions;
import com.asg.hb.sales.model.SetupDistricts;
import com.asg.hb.sales.repository.SetupUpazilasRepository;
import com.asg.hb.sales.repository.SetupDivisionsRepository;
import com.asg.hb.sales.repository.SetupDistrictsRepository;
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
public class SetupUpazilasServiceImpl implements SetupUpazilasService {

    private final SetupUpazilasRepository upazilaRepository;
    private final SetupDivisionsRepository divisionRepository;
    private final SetupDistrictsRepository districtRepository;

    @Override
    public List<SetupUpazilas> getAllSetupUpazilas() {
        return upazilaRepository.findAll();
    }

    @Override
    public SetupUpazilas getSetupUpazilasById(Long id) {
        return upazilaRepository.findById(id).orElse(null);
    }

    @Override
    public SetupUpazilas saveSetupUpazilas(SetupUpazilas upazila) {
        return upazilaRepository.save(upazila);
    }

    @Override
    public void deleteSetupUpazilas(Long id) {
        upazilaRepository.deleteById(id);
    }

    @Override
    public List<SetupUpazilasDTO> getAllSetupUpazilasDTO() {
        return upazilaRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<SetupUpazilasDTO> getAllSetupUpazilasDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<SetupUpazilas> upazilaPage = upazilaRepository.findAll(pageable);
        return upazilaPage.map(this::convertToDTO);
    }

    @Override
    public SetupUpazilasDTO getSetupUpazilasDTOById(Long id) {
        SetupUpazilas upazila = upazilaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Upazila not found with id: " + id));
        return convertToDTO(upazila);
    }

    @Override
    public SetupUpazilasDTO createSetupUpazilas(SetupUpazilasDTO upazilaDTO) {
        SetupUpazilas upazila = convertToEntity(upazilaDTO);
        SetupUpazilas savedUpazila = upazilaRepository.save(upazila);
        return convertToDTO(savedUpazila);
    }

    @Override
    public SetupUpazilasDTO updateSetupUpazilas(Long id, SetupUpazilasDTO upazilaDTO) {
        SetupUpazilas existingUpazila = upazilaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Upazila not found with id: " + id));

        SetupDivisions division = divisionRepository.findById(upazilaDTO.getDivisionId())
                .orElseThrow(() -> new RuntimeException("Division not found with id: " + upazilaDTO.getDivisionId()));

        SetupDistricts district = districtRepository.findById(upazilaDTO.getDistrictId())
                .orElseThrow(() -> new RuntimeException("District not found with id: " + upazilaDTO.getDistrictId()));

        existingUpazila.setCode(upazilaDTO.getCode());
        existingUpazila.setDivision(division);
        existingUpazila.setDistrict(district);
        existingUpazila.setName(upazilaDTO.getName());
        existingUpazila.setNameBangla(upazilaDTO.getNameBangla());
        existingUpazila.setStatus(upazilaDTO.getStatus());

        SetupUpazilas updatedUpazila = upazilaRepository.save(existingUpazila);
        return convertToDTO(updatedUpazila);
    }

    @Override
    public List<SetupUpazilasDTO> getSetupUpazilasByDivisionId(Long divisionId) {
        return upazilaRepository.findByDivisionId(divisionId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<SetupUpazilasDTO> getSetupUpazilasByDistrictId(Long districtId) {
        return upazilaRepository.findByDistrictId(districtId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Utility methods for conversion
    private SetupUpazilasDTO convertToDTO(SetupUpazilas upazila) {
        if (upazila == null) {
            return null;
        }
        return new SetupUpazilasDTO(
                upazila.getId(),
                upazila.getCode(),
                upazila.getDivision() != null ? upazila.getDivision().getId() : null,
                upazila.getDivision() != null ? upazila.getDivision().getName() : null,
                upazila.getDistrict() != null ? upazila.getDistrict().getId() : null,
                upazila.getDistrict() != null ? upazila.getDistrict().getName() : null,
                upazila.getName(),
                upazila.getNameBangla(),
                upazila.getStatus()
        );
    }

    private SetupUpazilas convertToEntity(SetupUpazilasDTO upazilaDTO) {
        if (upazilaDTO == null) {
            return null;
        }

        SetupDivisions division = divisionRepository.findById(upazilaDTO.getDivisionId())
                .orElseThrow(() -> new RuntimeException("Division not found with id: " + upazilaDTO.getDivisionId()));

        SetupDistricts district = districtRepository.findById(upazilaDTO.getDistrictId())
                .orElseThrow(() -> new RuntimeException("District not found with id: " + upazilaDTO.getDistrictId()));

        SetupUpazilas upazila = new SetupUpazilas();
        upazila.setId(upazilaDTO.getId());
        upazila.setCode(upazilaDTO.getCode());
        upazila.setDivision(division);
        upazila.setDistrict(district);
        upazila.setName(upazilaDTO.getName());
        upazila.setNameBangla(upazilaDTO.getNameBangla());
        upazila.setStatus(upazilaDTO.getStatus() != null ? upazilaDTO.getStatus() : true);
        return upazila;
    }
}