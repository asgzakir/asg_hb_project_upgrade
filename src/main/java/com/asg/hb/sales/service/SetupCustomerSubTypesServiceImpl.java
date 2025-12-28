package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupCustomerSubTypesDTO;
import com.asg.hb.sales.model.SetupCustomerSubTypes;
import com.asg.hb.sales.model.SetupCustomerTypes;
import com.asg.hb.sales.repository.SetupCustomerSubTypesRepository;
import com.asg.hb.sales.repository.SetupCustomerTypesRepository;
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
public class SetupCustomerSubTypesServiceImpl implements SetupCustomerSubTypesService {

    private final SetupCustomerSubTypesRepository subTypeRepo;
    private final SetupCustomerTypesRepository customerTypeRepo;

    /* ---------- Basic CRUD ---------- */
    @Override
    public List<SetupCustomerSubTypes> getAllSetupCustomerSubTypes() {
        return subTypeRepo.findAll(Sort.by(Sort.Direction.ASC, "name"));
    }

    @Override
    public SetupCustomerSubTypes getSetupCustomerSubTypesById(Long id) {
        return subTypeRepo.findById(id).orElse(null);
    }

    @Override
    public SetupCustomerSubTypes saveSetupCustomerSubTypes(SetupCustomerSubTypes entity) {
        return subTypeRepo.save(entity);
    }

    @Override
    public void deleteSetupCustomerSubTypes(Long id) {
        subTypeRepo.deleteById(id);
    }

    /* ---------- DTO ---------- */
    @Override
    public List<SetupCustomerSubTypesDTO> getAllSetupCustomerSubTypesDTO() {
        return subTypeRepo.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream().map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<SetupCustomerSubTypesDTO> getAllSetupCustomerSubTypesDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        return subTypeRepo.findAll(pageable).map(this::convertToDTO);
    }

    @Override
    public List<SetupCustomerSubTypesDTO> getActiveSetupCustomerSubTypesByCustomerTypeId(Long customerTypeId) {
        return List.of();
    }

    @Override
    public List<SetupCustomerSubTypesDTO> getActiveSetupCustomerSubTypesDTO() {
        return subTypeRepo.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public SetupCustomerSubTypesDTO getSetupCustomerSubTypesDTOById(Long id) {
        SetupCustomerSubTypes entity = subTypeRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("CustomerSubType not found with id: " + id));
        return convertToDTO(entity);
    }

    @Override
    public SetupCustomerSubTypesDTO createSetupCustomerSubTypes(SetupCustomerSubTypesDTO dto) {
        SetupCustomerSubTypes entity = convertToEntity(dto);
        SetupCustomerSubTypes saved = subTypeRepo.save(entity);
        return convertToDTO(saved);
    }

    @Override
    public SetupCustomerSubTypesDTO updateSetupCustomerSubTypes(Long id, SetupCustomerSubTypesDTO dto) {
        SetupCustomerSubTypes existing = subTypeRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("CustomerSubType not found with id: " + id));

        existing.setCode(dto.getCode());
        existing.setName(dto.getName());
        existing.setNameBangla(dto.getNameBangla());
        existing.setStatus(dto.getStatus());

        // re-attach relationship
        SetupCustomerTypes type = customerTypeRepo.findById(dto.getCustomerTypeId())
                .orElseThrow(() -> new RuntimeException("CustomerType not found with id: " + dto.getCustomerTypeId()));
        existing.setSetupCustomerTypes(type);

        return convertToDTO(subTypeRepo.save(existing));
    }

    /* ---------- Utility ---------- */
    private SetupCustomerSubTypesDTO convertToDTO(SetupCustomerSubTypes e) {
        return new SetupCustomerSubTypesDTO(
                e.getId(),
                e.getCode(),
                e.getName(),
                e.getSetupCustomerTypes().getId(),
                e.getSetupCustomerTypes().getName(),
                e.getNameBangla(),
                e.getStatus()
        );
    }

    private SetupCustomerSubTypes convertToEntity(SetupCustomerSubTypesDTO d) {
        SetupCustomerTypes type = customerTypeRepo.findById(d.getCustomerTypeId())
                .orElseThrow(() -> new RuntimeException("CustomerType not found with id: " + d.getCustomerTypeId()));

        SetupCustomerSubTypes e = new SetupCustomerSubTypes();
        e.setId(d.getId());
        e.setCode(d.getCode());
        e.setName(d.getName());
        e.setNameBangla(d.getNameBangla());
        e.setStatus(d.getStatus() != null ? d.getStatus() : true);
        e.setSetupCustomerTypes(type);
        return e;
    }
}