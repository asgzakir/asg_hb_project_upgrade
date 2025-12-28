package com.asg.hb.accounts_previous.service;

import com.asg.hb.accounts_previous.dto.AccountGlTypeDTO;
import com.asg.hb.accounts_previous.model.AccountGlTypes;
import com.asg.hb.accounts_previous.repository.AccountGlTypesRepository;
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
public class AccountGlTypesServiceImpl implements AccountGlTypesService {

    private final AccountGlTypesRepository glTypeRepository;

    @Override
    public List<AccountGlTypes> getAllAccountGlTypes() {
        return glTypeRepository.findAll();
    }

    @Override
    public AccountGlTypes getAccountGlTypesById(Long id) {
        return glTypeRepository.findById(id).orElse(null);
    }

    @Override
    public AccountGlTypes saveAccountGlTypes(AccountGlTypes glType) {
        return glTypeRepository.save(glType);
    }

    @Override
    public void deleteAccountGlTypes(Long id) {
        glTypeRepository.deleteById(id);
    }

    @Override
    public List<AccountGlTypeDTO> getAllAccountGlTypesDTO() {
        return glTypeRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AccountGlTypeDTO> getAllAccountGlTypesDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<AccountGlTypes> glTypePage = glTypeRepository.findAll(pageable);
        return glTypePage.map(this::convertToDTO);
    }

    @Override
    public AccountGlTypeDTO getAccountGlTypesDTOById(Long id) {
        AccountGlTypes glType = glTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("GL Type not found with id: " + id));
        return convertToDTO(glType);
    }

    @Override
    public AccountGlTypeDTO createAccountGlTypes(AccountGlTypeDTO glTypeDTO) {
        AccountGlTypes glType = convertToEntity(glTypeDTO);
        AccountGlTypes savedGlType = glTypeRepository.save(glType);
        return convertToDTO(savedGlType);
    }

    @Override
    public AccountGlTypeDTO updateAccountGlTypes(Long id, AccountGlTypeDTO glTypeDTO) {
        AccountGlTypes existingGlType = glTypeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("GL Type not found with id: " + id));

        existingGlType.setCode(glTypeDTO.getCode());
        existingGlType.setName(glTypeDTO.getName());
        existingGlType.setNameBangla(glTypeDTO.getNameBangla());
        existingGlType.setStatus(glTypeDTO.getStatus());

        AccountGlTypes updatedGlType = glTypeRepository.save(existingGlType);
        return convertToDTO(updatedGlType);
    }

    // Utility methods for conversion
    private AccountGlTypeDTO convertToDTO(AccountGlTypes glType) {
        if (glType == null) {
            return null;
        }
        return new AccountGlTypeDTO(
                glType.getId(),
                glType.getCode(),
                glType.getName(),
                glType.getNameBangla(),
                glType.getStatus()
        );
    }

    private AccountGlTypes convertToEntity(AccountGlTypeDTO glTypeDTO) {
        if (glTypeDTO == null) {
            return null;
        }

        AccountGlTypes glType = new AccountGlTypes();
        glType.setId(glTypeDTO.getId());
        glType.setCode(glTypeDTO.getCode());
        glType.setName(glTypeDTO.getName());
        glType.setNameBangla(glTypeDTO.getNameBangla());
        glType.setStatus(glTypeDTO.getStatus() != null ? glTypeDTO.getStatus() : true);
        return glType;
    }
}