package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountSubsidiaryDTO;
import com.asg.hb.accounts.model.AccountSubsidiary;
import com.asg.hb.accounts.repository.AccountSubsidiaryRepository;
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
public class AccountSubsidiaryServiceImpl implements AccountSubsidiaryService {

    private final AccountSubsidiaryRepository accountSubsidiaryRepository;

    @Override
    public List<AccountSubsidiary> getAllAccountSubsidiary() {
        return accountSubsidiaryRepository.findAll();
    }

    @Override
    public AccountSubsidiary getAccountSubsidiaryById(Long id) {
        return accountSubsidiaryRepository.findById(id).orElse(null);
    }

    @Override
    public AccountSubsidiary saveAccountSubsidiary(AccountSubsidiary accountSubsidiary) {
        return accountSubsidiaryRepository.save(accountSubsidiary);
    }

    @Override
    public void deleteAccountSubsidiary(Long id) {
        accountSubsidiaryRepository.deleteById(id);
    }

    @Override
    public List<AccountSubsidiaryDTO> getAllAccountSubsidiaryDTO() {
        return accountSubsidiaryRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AccountSubsidiaryDTO> getAllAccountSubsidiaryDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<AccountSubsidiary> accountSubsidiaryPage = accountSubsidiaryRepository.findAll(pageable);
        return accountSubsidiaryPage.map(this::convertToDTO);
    }

    @Override
    public AccountSubsidiaryDTO getAccountSubsidiaryDTOById(Long id) {
        AccountSubsidiary accountSubsidiary = accountSubsidiaryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("AccountSubsidiary not found with id: " + id));
        return convertToDTO(accountSubsidiary);
    }

    @Override
    @Transactional
    public AccountSubsidiaryDTO createAccountSubsidiary(AccountSubsidiaryDTO accountSubsidiaryDTO) {
        AccountSubsidiary accountSubsidiary = convertToEntity(accountSubsidiaryDTO);
        // Generate unique code if not provided
        if (accountSubsidiary.getCode() == null || accountSubsidiary.getCode().isEmpty()) {
            accountSubsidiary.setCode(generateNextCode());
        }
        AccountSubsidiary savedAccountSubsidiary = accountSubsidiaryRepository.save(accountSubsidiary);
        return convertToDTO(savedAccountSubsidiary);
    }

    @Override
    @Transactional
    public AccountSubsidiaryDTO updateAccountSubsidiary(Long id, AccountSubsidiaryDTO accountSubsidiaryDTO) {
        AccountSubsidiary existingAccountSubsidiary = accountSubsidiaryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("AccountSubsidiary not found with id: " + id));

        // Code should not be updated, so we keep the existing code
        // existingAccountSubsidiary.setCode(accountSubsidiaryDTO.getCode());
        existingAccountSubsidiary.setName(accountSubsidiaryDTO.getName());
        existingAccountSubsidiary.setNameBangla(accountSubsidiaryDTO.getNameBangla());
        existingAccountSubsidiary.setStatus(accountSubsidiaryDTO.getStatus());

        AccountSubsidiary updatedAccountSubsidiary = accountSubsidiaryRepository.save(existingAccountSubsidiary);
        return convertToDTO(updatedAccountSubsidiary);
    }

    /**
     * Generate next unique code
     */
    private String generateNextCode() {
        Long maxCode = findMaxNumericCode();
        long nextCode = (maxCode==0) ? 1000000L : maxCode + 1;
        return String.valueOf(nextCode);
    }

    public Long findMaxNumericCode() {
            List<String> codes = accountSubsidiaryRepository.findAllCodes();

            return codes.stream()
                    .filter(code -> code.matches("^[0-9]+$"))
                    .map(Long::parseLong)
                    .max(Long::compareTo)
                    .orElse(0L);
    }

    // Utility methods for conversion
    private AccountSubsidiaryDTO convertToDTO(AccountSubsidiary accountSubsidiary) {
        if (accountSubsidiary == null) {
            return null;
        }
        AccountSubsidiaryDTO dto = new AccountSubsidiaryDTO();
        dto.setId(accountSubsidiary.getId());
        dto.setCode(accountSubsidiary.getCode());
        dto.setName(accountSubsidiary.getName());
        dto.setNameBangla(accountSubsidiary.getNameBangla());
        dto.setStatus(accountSubsidiary.getStatus());
        return dto;
    }

    private AccountSubsidiary convertToEntity(AccountSubsidiaryDTO accountSubsidiaryDTO) {
        if (accountSubsidiaryDTO == null) {
            return null;
        }

        AccountSubsidiary accountSubsidiary = new AccountSubsidiary();
        accountSubsidiary.setId(accountSubsidiaryDTO.getId());
        accountSubsidiary.setCode(accountSubsidiaryDTO.getCode());
        accountSubsidiary.setName(accountSubsidiaryDTO.getName());
        accountSubsidiary.setNameBangla(accountSubsidiaryDTO.getNameBangla());
        accountSubsidiary.setStatus(accountSubsidiaryDTO.getStatus() != null ? accountSubsidiaryDTO.getStatus() : true);
        return accountSubsidiary;
    }
}