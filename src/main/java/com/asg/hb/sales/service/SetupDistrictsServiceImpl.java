package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupDistrictsDTO;
import com.asg.hb.sales.model.SetupDistricts;
import com.asg.hb.sales.model.SetupDivisions;
import com.asg.hb.sales.repository.SetupDistrictsRepository;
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
public class SetupDistrictsServiceImpl implements SetupDistrictsService {

    private final SetupDistrictsRepository districtRepository;
    private final SetupDivisionsRepository divisionRepository;

    @Override
    public List<SetupDistricts> getAllDistricts() {
        return districtRepository.findAll();
    }

    @Override
    public SetupDistricts getDistrictById(Long id) {
        return districtRepository.findById(id).orElse(null);
    }

    @Override
    public SetupDistricts saveDistrict(SetupDistricts district) {
        return districtRepository.save(district);
    }

    @Override
    public void deleteDistrict(Long id) {
        districtRepository.deleteById(id);
    }

    @Override
    public List<SetupDistrictsDTO> getAllSetupDistrictsDTO() {
        return districtRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<SetupDistrictsDTO> getAllDistrictsDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<SetupDistricts> districtPage = districtRepository.findAll(pageable);
        return districtPage.map(this::convertToDTO);
    }

    @Override
    public SetupDistrictsDTO getDistrictDTOById(Long id) {
        SetupDistricts district = districtRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("District not found with id: " + id));
        return convertToDTO(district);
    }

    @Override
    public SetupDistrictsDTO createDistrict(SetupDistrictsDTO districtDTO) {
        SetupDistricts district = convertToEntity(districtDTO);
        SetupDistricts savedDistrict = districtRepository.save(district);
        return convertToDTO(savedDistrict);
    }

    @Override
    public SetupDistrictsDTO updateDistrict(Long id, SetupDistrictsDTO districtDTO) {
        SetupDistricts existingDistrict = districtRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("District not found with id: " + id));

        SetupDivisions division = divisionRepository.findById(districtDTO.getDivisionId())
                .orElseThrow(() -> new RuntimeException("Division not found with id: " + districtDTO.getDivisionId()));

        existingDistrict.setCode(districtDTO.getCode());
        existingDistrict.setDivision(division);
        existingDistrict.setName(districtDTO.getName());
        existingDistrict.setNameBangla(districtDTO.getNameBangla());
        existingDistrict.setStatus(districtDTO.getStatus());

        SetupDistricts updatedDistrict = districtRepository.save(existingDistrict);
        return convertToDTO(updatedDistrict);
    }

    @Override
    public List<SetupDistrictsDTO> getDistrictsByDivisionId(Long divisionId) {
        return districtRepository.findByDivisionId(divisionId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Utility methods for conversion
    private SetupDistrictsDTO convertToDTO(SetupDistricts district) {
        if (district == null) {
            return null;
        }
        return new SetupDistrictsDTO(
                district.getId(),
                district.getCode(),
                district.getDivision() != null ? district.getDivision().getId() : null,
                district.getDivision() != null ? district.getDivision().getName() : null,
                district.getName(),
                district.getNameBangla(),
                district.getStatus()
        );
    }

    private SetupDistricts convertToEntity(SetupDistrictsDTO districtDTO) {
        if (districtDTO == null) {
            return null;
        }

        SetupDivisions division = divisionRepository.findById(districtDTO.getDivisionId())
                .orElseThrow(() -> new RuntimeException("Division not found with id: " + districtDTO.getDivisionId()));

        SetupDistricts district = new SetupDistricts();
        district.setId(districtDTO.getId());
        district.setCode(districtDTO.getCode());
        district.setDivision(division);
        district.setName(districtDTO.getName());
        district.setNameBangla(districtDTO.getNameBangla());
        district.setStatus(districtDTO.getStatus() != null ? districtDTO.getStatus() : true);
        return district;
    }
}