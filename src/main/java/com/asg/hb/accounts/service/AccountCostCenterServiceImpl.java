package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountCostCenterDTO;
import com.asg.hb.accounts.model.AccountCostCenter;
import com.asg.hb.accounts.repository.AccountCostCenterRepository;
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
public class AccountCostCenterServiceImpl implements AccountCostCenterService {

    private final AccountCostCenterRepository accountCostCenterRepository;

    @Override
    public List<AccountCostCenter> getAllAccountCostCenter() {
        return accountCostCenterRepository.findAll();
    }

    @Override
    public AccountCostCenter getAccountCostCenterById(Long id) {
        return accountCostCenterRepository.findById(id).orElse(null);
    }

    @Override
    public AccountCostCenter saveAccountCostCenter(AccountCostCenter accountCostCenter) {
        return accountCostCenterRepository.save(accountCostCenter);
    }

    @Override
    public void deleteAccountCostCenter(Long id) {
        accountCostCenterRepository.deleteById(id);
    }

    @Override
    public List<AccountCostCenterDTO> getAllAccountCostCentersDTO() {
        return accountCostCenterRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AccountCostCenterDTO> getAllAccountCostCenterDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<AccountCostCenter> accountCostCenterPage = accountCostCenterRepository.findAll(pageable);
        return accountCostCenterPage.map(this::convertToDTO);
    }

    @Override
    public AccountCostCenterDTO getAccountCostCenterDTOById(Long id) {
        AccountCostCenter accountCostCenter = accountCostCenterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("AccountCostCenter not found with id: " + id));
        return convertToDTO(accountCostCenter);
    }

    @Override
    @Transactional
    public AccountCostCenterDTO createAccountCostCenter(AccountCostCenterDTO accountCostCenterDTO) {
        AccountCostCenter accountCostCenter = convertToEntity(accountCostCenterDTO);
        // Generate unique code if not provided
        if (accountCostCenter.getCode() == null || accountCostCenter.getCode().isEmpty()) {
            accountCostCenter.setCode(generateNextCode());
        }
        AccountCostCenter savedAccountCostCenter = accountCostCenterRepository.save(accountCostCenter);
        return convertToDTO(savedAccountCostCenter);
    }

    @Override
    @Transactional
    public AccountCostCenterDTO updateAccountCostCenter(Long id, AccountCostCenterDTO accountCostCenterDTO) {
        AccountCostCenter existingAccountCostCenter = accountCostCenterRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("AccountCostCenter not found with id: " + id));

        // Code should not be updated, so we keep the existing code
        // existingAccountCostCenter.setCode(accountCostCenterDTO.getCode());
        existingAccountCostCenter.setName(accountCostCenterDTO.getName());
        existingAccountCostCenter.setNameBangla(accountCostCenterDTO.getNameBangla());
        existingAccountCostCenter.setRemarks(accountCostCenterDTO.getRemarks());
        existingAccountCostCenter.setStatus(accountCostCenterDTO.getStatus());

        AccountCostCenter updatedAccountCostCenter = accountCostCenterRepository.save(existingAccountCostCenter);
        return convertToDTO(updatedAccountCostCenter);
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
            List<String> codes = accountCostCenterRepository.findAllCodes();

            return codes.stream()
                    .filter(code -> code.matches("^[0-9]+$"))
                    .map(Long::parseLong)
                    .max(Long::compareTo)
                    .orElse(0L);
    }

    // Utility methods for conversion
    private AccountCostCenterDTO convertToDTO(AccountCostCenter accountCostCenter) {
        if (accountCostCenter == null) {
            return null;
        }
        AccountCostCenterDTO dto = new AccountCostCenterDTO();
        dto.setId(accountCostCenter.getId());
        dto.setCode(accountCostCenter.getCode());
        dto.setName(accountCostCenter.getName());
        dto.setNameBangla(accountCostCenter.getNameBangla());
        dto.setRemarks(accountCostCenter.getRemarks());
        dto.setStatus(accountCostCenter.getStatus());
        return dto;
    }

    private AccountCostCenter convertToEntity(AccountCostCenterDTO accountCostCenterDTO) {
        if (accountCostCenterDTO == null) {
            return null;
        }

        AccountCostCenter accountCostCenter = new AccountCostCenter();
        accountCostCenter.setId(accountCostCenterDTO.getId());
        accountCostCenter.setCode(accountCostCenterDTO.getCode());
        accountCostCenter.setName(accountCostCenterDTO.getName());
        accountCostCenter.setNameBangla(accountCostCenterDTO.getNameBangla());
        accountCostCenter.setRemarks(accountCostCenterDTO.getRemarks());
        accountCostCenter.setStatus(accountCostCenterDTO.getStatus() != null ? accountCostCenterDTO.getStatus() : true);
        return accountCostCenter;
    }
}