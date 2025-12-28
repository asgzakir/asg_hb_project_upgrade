package com.asg.hb.hrm.service;

import com.asg.hb.hrm.dto.HrmEmployeesDTO;
import com.asg.hb.hrm.model.HrmEmployees;
import com.asg.hb.hrm.repository.HrmEmployeesRepository;
import com.asg.hb.hrm.model.HrmDepartments;
import com.asg.hb.hrm.repository.HrmDepartmentsRepository;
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
public class HrmEmployeesServiceImpl implements HrmEmployeesService {

    private final HrmEmployeesRepository hrmEmployeesRepository;
    private final HrmDepartmentsRepository DepartmentsRepository;
    private final HrmDesignationsRepository DesignationsRepository;

    @Override
    public List<HrmEmployees> getAllHrmEmployees() {
        return hrmEmployeesRepository.findAll();
    }

    @Override
    public HrmEmployees getHrmEmployeesById(Long id) {
        return hrmEmployeesRepository.findById(id).orElse(null);
    }

    @Override
    public HrmEmployees saveHrmEmployees(HrmEmployees hrmEmployees) {
        return hrmEmployeesRepository.save(hrmEmployees);
    }

    @Override
    public void deleteHrmEmployees(Long id) {
        hrmEmployeesRepository.deleteById(id);
    }

    @Override
    public List<HrmEmployeesDTO> getAllHrmEmployeesDTO() {
        return hrmEmployeesRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<HrmEmployeesDTO> getAllHrmEmployeesDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<HrmEmployees> hrmEmployeesPage = hrmEmployeesRepository.findAll(pageable);
        return hrmEmployeesPage.map(this::convertToDTO);
    }

    @Override
    public HrmEmployeesDTO getHrmEmployeesDTOById(Long id) {
        HrmEmployees hrmEmployees = hrmEmployeesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("HrmEmployees not found with id: " + id));
        return convertToDTO(hrmEmployees);
    }

    @Override
    @Transactional
    public HrmEmployeesDTO createHrmEmployees(HrmEmployeesDTO hrmEmployeesDTO) {
        HrmEmployees hrmEmployees = convertToEntity(hrmEmployeesDTO);
        // Generate unique code if not provided
        if (hrmEmployees.getCode() == null || hrmEmployees.getCode().isEmpty()) {
            hrmEmployees.setCode(generateNextCode());
        }
        HrmEmployees savedHrmEmployees = hrmEmployeesRepository.save(hrmEmployees);
        return convertToDTO(savedHrmEmployees);
    }

    @Override
    @Transactional
    public HrmEmployeesDTO updateHrmEmployees(Long id, HrmEmployeesDTO hrmEmployeesDTO) {
        HrmEmployees existingHrmEmployees = hrmEmployeesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("HrmEmployees not found with id: " + id));

        HrmDepartments Departments = DepartmentsRepository.findById(hrmEmployeesDTO.getDepartmentsId())
                .orElseThrow(() -> new RuntimeException("HrmDepartments not found with id: " + hrmEmployeesDTO.getDepartmentsId()));

        HrmDesignations Designations = DesignationsRepository.findById(hrmEmployeesDTO.getDesignationsId())
                .orElseThrow(() -> new RuntimeException("HrmDesignations not found with id: " + hrmEmployeesDTO.getDesignationsId()));

        // Code should not be updated, so we keep the existing code
        // existingHrmEmployees.setCode(hrmEmployeesDTO.getCode());
        existingHrmEmployees.setName(hrmEmployeesDTO.getName());
        existingHrmEmployees.setNameBangla(hrmEmployeesDTO.getNameBangla());
        existingHrmEmployees.setMobileNo(hrmEmployeesDTO.getMobileNo());
        existingHrmEmployees.setEmail(hrmEmployeesDTO.getEmail());
        existingHrmEmployees.setMaritalStatus(hrmEmployeesDTO.getMaritalStatus());
        existingHrmEmployees.setSpouseName(hrmEmployeesDTO.getSpouseName());
        existingHrmEmployees.setFatherName(hrmEmployeesDTO.getFatherName());
        existingHrmEmployees.setMotherName(hrmEmployeesDTO.getMotherName());
        existingHrmEmployees.setGender(hrmEmployeesDTO.getGender());
        existingHrmEmployees.setDateOfBirth(hrmEmployeesDTO.getDateOfBirth());
        existingHrmEmployees.setNidNumber(hrmEmployeesDTO.getNidNumber());
        existingHrmEmployees.setJoiningDate(hrmEmployeesDTO.getJoiningDate());
        existingHrmEmployees.setEmployeeType(hrmEmployeesDTO.getEmployeeType());
        existingHrmEmployees.setPresentAddress(hrmEmployeesDTO.getPresentAddress());
        existingHrmEmployees.setPermanentAddress(hrmEmployeesDTO.getPermanentAddress());
        existingHrmEmployees.setEmergencyContactName(hrmEmployeesDTO.getEmergencyContactName());
        existingHrmEmployees.setEmergencyContactNumber(hrmEmployeesDTO.getEmergencyContactNumber());
        existingHrmEmployees.setStatus(hrmEmployeesDTO.getStatus());
        existingHrmEmployees.setDepartments(Departments);
        existingHrmEmployees.setDesignations(Designations);

        HrmEmployees updatedHrmEmployees = hrmEmployeesRepository.save(existingHrmEmployees);
        return convertToDTO(updatedHrmEmployees);
    }

    /**
     * Generate next unique code
     */
    private String generateNextCode() {
        Long maxCode = findMaxNumericCode();
        long nextCode = (maxCode==0) ? 1000001L : maxCode + 1;
        return String.valueOf(nextCode);
    }

    public Long findMaxNumericCode() {
            List<String> codes = hrmEmployeesRepository.findAllCodes();

            return codes.stream()
                    .filter(code -> code.matches("^[0-9]+$"))
                    .map(Long::parseLong)
                    .max(Long::compareTo)
                    .orElse(0L);
    }

    // Utility methods for conversion
    private HrmEmployeesDTO convertToDTO(HrmEmployees hrmEmployees) {
        if (hrmEmployees == null) {
            return null;
        }
        HrmEmployeesDTO dto = new HrmEmployeesDTO();
        dto.setId(hrmEmployees.getId());
        dto.setCode(hrmEmployees.getCode());
        dto.setName(hrmEmployees.getName());
        dto.setNameBangla(hrmEmployees.getNameBangla());
        dto.setMobileNo(hrmEmployees.getMobileNo());
        dto.setEmail(hrmEmployees.getEmail());
        dto.setMaritalStatus(hrmEmployees.getMaritalStatus());
        dto.setSpouseName(hrmEmployees.getSpouseName());
        dto.setFatherName(hrmEmployees.getFatherName());
        dto.setMotherName(hrmEmployees.getMotherName());
        dto.setGender(hrmEmployees.getGender());
        dto.setDateOfBirth(hrmEmployees.getDateOfBirth());
        dto.setNidNumber(hrmEmployees.getNidNumber());
        dto.setJoiningDate(hrmEmployees.getJoiningDate());
        dto.setEmployeeType(hrmEmployees.getEmployeeType());
        dto.setPresentAddress(hrmEmployees.getPresentAddress());
        dto.setPermanentAddress(hrmEmployees.getPermanentAddress());
        dto.setEmergencyContactName(hrmEmployees.getEmergencyContactName());
        dto.setEmergencyContactNumber(hrmEmployees.getEmergencyContactNumber());
        dto.setStatus(hrmEmployees.getStatus());
        dto.setDepartmentsId(hrmEmployees.getDepartments().getId());
        dto.setDepartmentsName(hrmEmployees.getDepartments().getName());
        dto.setDesignationsId(hrmEmployees.getDesignations().getId());
        dto.setDesignationsName(hrmEmployees.getDesignations().getName());
        return dto;
    }

    private HrmEmployees convertToEntity(HrmEmployeesDTO hrmEmployeesDTO) {
        if (hrmEmployeesDTO == null) {
            return null;
        }

        HrmDepartments Departments = DepartmentsRepository.findById(hrmEmployeesDTO.getDepartmentsId())
                .orElseThrow(() -> new RuntimeException("HrmDepartments not found with id: " + hrmEmployeesDTO.getDepartmentsId()));

        HrmDesignations Designations = DesignationsRepository.findById(hrmEmployeesDTO.getDesignationsId())
                .orElseThrow(() -> new RuntimeException("HrmDesignations not found with id: " + hrmEmployeesDTO.getDesignationsId()));

        HrmEmployees hrmEmployees = new HrmEmployees();
        hrmEmployees.setId(hrmEmployeesDTO.getId());
        hrmEmployees.setCode(hrmEmployeesDTO.getCode());
        hrmEmployees.setName(hrmEmployeesDTO.getName());
        hrmEmployees.setNameBangla(hrmEmployeesDTO.getNameBangla());
        hrmEmployees.setMobileNo(hrmEmployeesDTO.getMobileNo());
        hrmEmployees.setEmail(hrmEmployeesDTO.getEmail());
        hrmEmployees.setMaritalStatus(hrmEmployeesDTO.getMaritalStatus());
        hrmEmployees.setSpouseName(hrmEmployeesDTO.getSpouseName());
        hrmEmployees.setFatherName(hrmEmployeesDTO.getFatherName());
        hrmEmployees.setMotherName(hrmEmployeesDTO.getMotherName());
        hrmEmployees.setGender(hrmEmployeesDTO.getGender());
        hrmEmployees.setDateOfBirth(hrmEmployeesDTO.getDateOfBirth());
        hrmEmployees.setNidNumber(hrmEmployeesDTO.getNidNumber());
        hrmEmployees.setJoiningDate(hrmEmployeesDTO.getJoiningDate());
        hrmEmployees.setEmployeeType(hrmEmployeesDTO.getEmployeeType());
        hrmEmployees.setPresentAddress(hrmEmployeesDTO.getPresentAddress());
        hrmEmployees.setPermanentAddress(hrmEmployeesDTO.getPermanentAddress());
        hrmEmployees.setEmergencyContactName(hrmEmployeesDTO.getEmergencyContactName());
        hrmEmployees.setEmergencyContactNumber(hrmEmployeesDTO.getEmergencyContactNumber());
        hrmEmployees.setStatus(hrmEmployeesDTO.getStatus() != null ? hrmEmployeesDTO.getStatus() : true);
        hrmEmployees.setDepartments(Departments);
        hrmEmployees.setDesignations(Designations);
        return hrmEmployees;
    }
}