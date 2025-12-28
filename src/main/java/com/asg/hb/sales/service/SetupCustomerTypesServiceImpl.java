package com.asg.hb.sales.service;

import com.asg.hb.sales.dto.SetupCustomerTypesDTO;
import com.asg.hb.sales.model.SetupCustomerTypes;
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
public class SetupCustomerTypesServiceImpl implements SetupCustomerTypesService {

    private final SetupCustomerTypesRepository customerTypeRepository;

    @Override
    public List<SetupCustomerTypes> getAllSetupCustomerTypes() {
        return customerTypeRepository.findAll();
    }

    @Override
    public SetupCustomerTypes getSetupCustomerTypesById(Long id) {
        return customerTypeRepository.findById(id).orElse(null);
    }

    @Override
    public SetupCustomerTypes saveSetupCustomerTypes(SetupCustomerTypes customerType) {
        return customerTypeRepository.save(customerType);
    }

    @Override
    public void deleteSetupCustomerTypes(Long id) {
        customerTypeRepository.deleteById(id);
    }

    // DTO methods
    @Override
    public List<SetupCustomerTypesDTO> getAllSetupCustomerTypesDTO() {
        return customerTypeRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<SetupCustomerTypesDTO> getAllSetupCustomerTypesDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<SetupCustomerTypes> customerTypePage = customerTypeRepository.findAll(pageable);
        return customerTypePage.map(this::convertToDTO);
    }

    @Override
    public List<SetupCustomerTypesDTO> getActiveSetupCustomerTypesDTO() {
        return customerTypeRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public SetupCustomerTypesDTO getSetupCustomerTypesDTOById(Long id) {
        SetupCustomerTypes customerType = customerTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer Type not found with id: " + id));
        return convertToDTO(customerType);
    }

    @Override
    public SetupCustomerTypesDTO createSetupCustomerTypes(SetupCustomerTypesDTO customerTypeDTO) {
        SetupCustomerTypes customerType = convertToEntity(customerTypeDTO);
        SetupCustomerTypes savedCustomerType = customerTypeRepository.save(customerType);
        return convertToDTO(savedCustomerType);
    }

    @Override
    public SetupCustomerTypesDTO updateSetupCustomerTypes(Long id, SetupCustomerTypesDTO customerTypeDTO) {
        SetupCustomerTypes existingCustomerType = customerTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer Type not found with id: " + id));

        existingCustomerType.setCode(customerTypeDTO.getCode());
        existingCustomerType.setName(customerTypeDTO.getName());
        existingCustomerType.setNameBangla(customerTypeDTO.getNameBangla());
        existingCustomerType.setStatus(customerTypeDTO.getStatus());

        SetupCustomerTypes updatedCustomerType = customerTypeRepository.save(existingCustomerType);
        return convertToDTO(updatedCustomerType);
    }

    // Utility methods for conversion
    private SetupCustomerTypesDTO convertToDTO(SetupCustomerTypes customerType) {
        if (customerType == null) {
            return null;
        }
        return new SetupCustomerTypesDTO(
                customerType.getId(),
                customerType.getCode(),
                customerType.getName(),
                customerType.getNameBangla(),
                customerType.getStatus()
        );
    }

    private SetupCustomerTypes convertToEntity(SetupCustomerTypesDTO customerTypeDTO) {
        if (customerTypeDTO == null) {
            return null;
        }
        SetupCustomerTypes customerType = new SetupCustomerTypes();
        customerType.setId(customerTypeDTO.getId());
        customerType.setCode(customerTypeDTO.getCode());
        customerType.setName(customerTypeDTO.getName());
        customerType.setNameBangla(customerTypeDTO.getNameBangla());
        customerType.setStatus(customerTypeDTO.getStatus() != null ? customerTypeDTO.getStatus() : true);
        return customerType;
    }
}
