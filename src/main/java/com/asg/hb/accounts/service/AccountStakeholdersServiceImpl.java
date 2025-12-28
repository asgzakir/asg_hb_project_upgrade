package com.asg.hb.accounts.service;

import com.asg.hb.accounts.dto.AccountStakeholdersDTO;
import com.asg.hb.accounts.repository.AccountStakeholdersRepository;
import com.asg.hb.accounts.repository.AccountStakeholderLedgerMappingRepository;
import com.asg.hb.common.util.ApprovalStatus;
import com.asg.hb.accounts.model.AccountStakeholders;
import com.asg.hb.admin.model.User;
import com.asg.hb.admin.repository.UserRepository;
import com.asg.hb.sales.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountStakeholdersServiceImpl implements AccountStakeholdersService {

    private final AccountStakeholdersRepository customerRepository;
    private final SetupDivisionsRepository divisionRepository;
    private final SetupAreasRepository areaRepository;
    private final SetupMarketsRepository marketRepository;
    private final SetupDistrictsRepository districtRepository;
    private final SetupUpazilasRepository upazilaRepository;
    private final SetupThanasRepository thanaRepository;
    private final SetupCustomerTypesRepository customerTypeRepository;
    private final SetupCustomerSubTypesRepository customerSubTypeRepository;
    private final UserRepository userRepository;
    private final AccountStakeholderLedgerMappingRepository mappingRepository;
    private final AccountStakeholderLedgerMappingService mappingService;

    @Override
    public List<AccountStakeholders> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Override
    public AccountStakeholders getCustomerById(Long id) {
        return customerRepository.findById(id).orElse(null);
    }

    @Override
    public AccountStakeholders saveCustomer(AccountStakeholders customer) {
        return customerRepository.save(customer);
    }

    @Override
    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }

    @Override
    public List<AccountStakeholdersDTO> getAllAccountStakeholdersDTO() {
        return customerRepository.findAll(Sort.by(Sort.Direction.ASC, "businessName"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<AccountStakeholdersDTO> getAllCustomersDTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "businessName"));
        Page<AccountStakeholders> customerPage = customerRepository.findAll(pageable);
        return customerPage.map(this::convertToDTO);
    }

    @Override
    public Page<AccountStakeholdersDTO> getAllCustomersDTOPaginatedType(List<String> businessPartyType, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "businessName"));
        Page<AccountStakeholders> customerPage = customerRepository.findByBusinessPartyTypeIn(businessPartyType, pageable);
        return customerPage.map(this::convertToDTO);
    }

    @Override
    public AccountStakeholdersDTO getCustomerDTOById(Long id) {
        AccountStakeholders customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        return convertToDTO(customer);
    }

    @Override
    @Transactional
    public AccountStakeholdersDTO createCustomer(AccountStakeholdersDTO customerDTO) {
        AccountStakeholders customer = convertToEntity(customerDTO);
        String partyType = customer.getBusinessPartyType();
        customer.setCode(generateNextCode(partyType));
        customer.setApprovedStatus(ApprovalStatus.PROGRESS);

        // Set default customer type if not provided
        if (customer.getBusinessPartyType() == null || customer.getBusinessPartyType().isEmpty()) {
            customer.setBusinessPartyType("CUS");
        }

        // Clear customer type and sub type if customer_type is CUS
        if ("CUS".equals(customer.getBusinessPartyType())) {
            customer.setSetupCustomerTypes(null);
            customer.setSetupCustomerSubTypes(null);
        }

        AccountStakeholders savedCustomer = customerRepository.save(customer);

        // Save chart of accounts mappings
        if (customerDTO.getChartOfAccountsIds() != null && !customerDTO.getChartOfAccountsIds().isEmpty()) {
            mappingService.saveMappings(savedCustomer.getId(), savedCustomer.getBusinessPartyType(),
                    customerDTO.getChartOfAccountsIds());
        }

        return convertToDTO(savedCustomer);
    }

    @Override
    public String generateNextCode(String partyType) {
        List<AccountStakeholders> allCustomers = customerRepository.findByBusinessPartyTypeOrderByCodeDesc(partyType);

        if (allCustomers.isEmpty()) {
            int value = switch (partyType) {
                case "CUS" -> 1000001;
                case "VEN" -> 2000001;
                case "NCUS" -> 3000001;
                case "EMP" -> 4000001;
                default -> 5000001;
            };
            return String.valueOf(value);
        }

        try {
            String lastCode = allCustomers.get(0).getCode();
            long nextNumber = Long.parseLong(lastCode) + 1;
            return String.format("%06d", nextNumber);
        } catch (NumberFormatException e) {
            return "5000001";
        }
    }

    @Override
    @Transactional
    public AccountStakeholdersDTO updateCustomer(Long id, AccountStakeholdersDTO customerDTO) {
        AccountStakeholders existingCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));

        existingCustomer.setBusinessName(customerDTO.getBusinessName());
        existingCustomer.setBusinessNameBangla(customerDTO.getBusinessNameBangla());
        existingCustomer.setProNameBangla(customerDTO.getProNameBangla());
        existingCustomer.setContactNo1(customerDTO.getContactNo1());
        existingCustomer.setContactNo2(customerDTO.getContactNo2());
        existingCustomer.setNid(customerDTO.getNid());
        existingCustomer.setCreditLimit(customerDTO.getCreditLimit());
        existingCustomer.setRefCustomerId(customerDTO.getRefCustomerId());
        existingCustomer.setRefName(customerDTO.getRefName());
        existingCustomer.setRefContactNo(customerDTO.getRefContactNo());
        existingCustomer.setRemarks(customerDTO.getRemarks());
        existingCustomer.setComments(customerDTO.getComments());

        // Handle new customer type fields
        String custType = customerDTO.getBusinessPartyType();
        if (custType == null || custType.isEmpty()) {
            custType = "CUS";
        }
        existingCustomer.setBusinessPartyType(custType);

        if ("NCUS".equals(custType)) {
            if (customerDTO.getCustomerTypeId() != null) {
                existingCustomer.setSetupCustomerTypes(
                        customerTypeRepository.findById(customerDTO.getCustomerTypeId()).orElse(null)
                );
            } else {
                existingCustomer.setSetupCustomerTypes(null);
            }
            if (customerDTO.getCustomerSubTypeId() != null) {
                existingCustomer.setSetupCustomerSubTypes(
                        customerSubTypeRepository.findById(customerDTO.getCustomerSubTypeId()).orElse(null)
                );
            } else {
                existingCustomer.setSetupCustomerSubTypes(null);
            }
        } else {
            // Clear customer type and sub type if customer_type is CUS
            existingCustomer.setSetupCustomerTypes(null);
            existingCustomer.setSetupCustomerSubTypes(null);
        }

        if (customerDTO.getDivisionId() != null) {
            existingCustomer.setDivision(divisionRepository.findById(customerDTO.getDivisionId()).orElse(null));
        }
        if (customerDTO.getAreaId() != null) {
            existingCustomer.setArea(areaRepository.findById(customerDTO.getAreaId()).orElse(null));
        }
        if (customerDTO.getMarketId() != null) {
            existingCustomer.setMarket(marketRepository.findById(customerDTO.getMarketId()).orElse(null));
        }
        if (customerDTO.getDivisionAddressId() != null) {
            existingCustomer.setDivisionAddress(divisionRepository.findById(customerDTO.getDivisionAddressId()).orElse(null));
        } else {
            existingCustomer.setDivisionAddress(null);
        }
        if (customerDTO.getDistrictId() != null) {
            existingCustomer.setDistrict(districtRepository.findById(customerDTO.getDistrictId()).orElse(null));
        }
        if (customerDTO.getUpazilaId() != null) {
            existingCustomer.setUpazila(upazilaRepository.findById(customerDTO.getUpazilaId()).orElse(null));
        }
        if (customerDTO.getThanaId() != null) {
            existingCustomer.setThana(thanaRepository.findById(customerDTO.getThanaId()).orElse(null));
        }

        existingCustomer.setHouseNo(customerDTO.getHouseNo());
        existingCustomer.setRoadNo(customerDTO.getRoadNo());
        existingCustomer.setAddressLine1(customerDTO.getAddressLine1());
        existingCustomer.setAddressLine2(customerDTO.getAddressLine2());
        existingCustomer.setProfilePicture(customerDTO.getProfilePicture());
        existingCustomer.setStatus(customerDTO.getStatus());

        AccountStakeholders updatedCustomer = customerRepository.save(existingCustomer);

        // Update chart of accounts mappings
        mappingService.saveMappings(updatedCustomer.getId(), updatedCustomer.getBusinessPartyType(),
                customerDTO.getChartOfAccountsIds());

        return convertToDTO(updatedCustomer);
    }

    @Override
    public List<AccountStakeholdersDTO> getCustomersByDivisionId(Long divisionId) {
        return customerRepository.findByDivisionId(divisionId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountStakeholdersDTO> getCustomersByAreaId(Long areaId) {
        return customerRepository.findByAreaId(areaId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountStakeholdersDTO> getCustomersByMarketId(Long marketId) {
        return customerRepository.findByMarketId(marketId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountStakeholdersDTO> getCustomersByDistrictId(Long districtId) {
        return customerRepository.findByDistrictId(districtId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountStakeholdersDTO> getCustomersByUpazilaId(Long upazilaId) {
        return customerRepository.findByUpazilaId(upazilaId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountStakeholdersDTO> getCustomersByThanaId(Long thanaId) {
        return customerRepository.findByThanaId(thanaId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountStakeholdersDTO> getCustomersByApprovedStatus(ApprovalStatus approvedStatus) {
        return customerRepository.findByApprovedStatus(approvedStatus)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AccountStakeholdersDTO approveCustomer(Long id, Long approvedById) {
        AccountStakeholders customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));

        User approvedBy = userRepository.findById(approvedById)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + approvedById));

        customer.setApprovedStatus(ApprovalStatus.APPROVED);
        customer.setApprovedDate(LocalDateTime.now());
        customer.setApprovedBy(approvedBy);

        AccountStakeholders updatedCustomer = customerRepository.save(customer);
        return convertToDTO(updatedCustomer);
    }

    @Override
    public AccountStakeholdersDTO rejectCustomer(Long id) {
        AccountStakeholders customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));

        customer.setApprovedStatus(ApprovalStatus.REJECTED);
        customer.setApprovedDate(LocalDateTime.now());

        AccountStakeholders updatedCustomer = customerRepository.save(customer);
        return convertToDTO(updatedCustomer);
    }

    // Utility methods for conversion
    private AccountStakeholdersDTO convertToDTO(AccountStakeholders customer) {
        if (customer == null) {
            return null;
        }

        // Get chart of accounts mappings
        List<Long> chartOfAccountsIds = mappingRepository.findByStakeholderId(customer.getId())
                .stream()
                .map(m -> m.getChartOfAccounts().getId())
                .collect(Collectors.toList());

        AccountStakeholdersDTO dto = new AccountStakeholdersDTO(
                customer.getId(),
                customer.getCode(),
                customer.getBusinessName(),
                customer.getBusinessNameBangla(),
                customer.getProNameBangla(),
                customer.getContactNo1(),
                customer.getContactNo2(),
                customer.getNid(),
                customer.getCreditLimit(),
                customer.getRefCustomerId(),
                customer.getRefName(),
                customer.getRefContactNo(),
                customer.getRemarks(),
                customer.getComments(),
                customer.getBusinessPartyType() != null ? customer.getBusinessPartyType() : "CUS",
                customer.getSetupCustomerTypes() != null ? customer.getSetupCustomerTypes().getId() : null,
                customer.getSetupCustomerTypes() != null ? customer.getSetupCustomerTypes().getName() : null,
                customer.getSetupCustomerSubTypes() != null ? customer.getSetupCustomerSubTypes().getId() : null,
                customer.getSetupCustomerSubTypes() != null ? customer.getSetupCustomerSubTypes().getName() : null,
                customer.getDivision() != null ? customer.getDivision().getId() : null,
                customer.getDivision() != null ? customer.getDivision().getName() : null,
                customer.getArea() != null ? customer.getArea().getId() : null,
                customer.getArea() != null ? customer.getArea().getName() : null,
                customer.getMarket() != null ? customer.getMarket().getId() : null,
                customer.getMarket() != null ? customer.getMarket().getName() : null,
                customer.getDivisionAddress() != null ? customer.getDivisionAddress().getId() : null,
                customer.getDivisionAddress() != null ? customer.getDivisionAddress().getName() : null,
                customer.getDistrict() != null ? customer.getDistrict().getId() : null,
                customer.getDistrict() != null ? customer.getDistrict().getName() : null,
                customer.getUpazila() != null ? customer.getUpazila().getId() : null,
                customer.getUpazila() != null ? customer.getUpazila().getName() : null,
                customer.getThana() != null ? customer.getThana().getId() : null,
                customer.getThana() != null ? customer.getThana().getName() : null,
                customer.getHouseNo(),
                customer.getRoadNo(),
                customer.getAddressLine1(),
                customer.getAddressLine2(),
                customer.getProfilePicture(),
                customer.getApprovedStatus(),
                customer.getApprovedDate(),
                customer.getApprovedBy() != null ? customer.getApprovedBy().getId() : null,
                customer.getApprovedBy() != null ? customer.getApprovedBy().getUsername() : null,
                customer.getStatus(),
                chartOfAccountsIds
        );

        return dto;
    }

    private AccountStakeholders convertToEntity(AccountStakeholdersDTO customerDTO) {
        if (customerDTO == null) {
            return null;
        }

        AccountStakeholders customer = new AccountStakeholders();
        customer.setId(customerDTO.getId());
        customer.setCode(customerDTO.getCode());
        customer.setBusinessName(customerDTO.getBusinessName());
        customer.setBusinessNameBangla(customerDTO.getBusinessNameBangla());
        customer.setProNameBangla(customerDTO.getProNameBangla());
        customer.setContactNo1(customerDTO.getContactNo1());
        customer.setContactNo2(customerDTO.getContactNo2());
        customer.setNid(customerDTO.getNid());
        customer.setCreditLimit(customerDTO.getCreditLimit());
        customer.setRefCustomerId(customerDTO.getRefCustomerId());
        customer.setRefName(customerDTO.getRefName());
        customer.setRefContactNo(customerDTO.getRefContactNo());
        customer.setRemarks(customerDTO.getRemarks());
        customer.setComments(customerDTO.getComments());

        // Handle new customer type fields
        String businessPartyType = customerDTO.getBusinessPartyType();
        if (businessPartyType == null || businessPartyType.isEmpty()) {
            businessPartyType = "CUS";
        }
        customer.setBusinessPartyType(businessPartyType);

        if ("NCUS".equals(businessPartyType)) {
            if (customerDTO.getCustomerTypeId() != null) {
                customer.setSetupCustomerTypes(
                        customerTypeRepository.findById(customerDTO.getCustomerTypeId()).orElse(null)
                );
            }
            if (customerDTO.getCustomerSubTypeId() != null) {
                customer.setSetupCustomerSubTypes(
                        customerSubTypeRepository.findById(customerDTO.getCustomerSubTypeId()).orElse(null)
                );
            }
        }

        if (customerDTO.getDivisionId() != null) {
            customer.setDivision(divisionRepository.findById(customerDTO.getDivisionId()).orElse(null));
        }
        if (customerDTO.getAreaId() != null) {
            customer.setArea(areaRepository.findById(customerDTO.getAreaId()).orElse(null));
        }
        if (customerDTO.getMarketId() != null) {
            customer.setMarket(marketRepository.findById(customerDTO.getMarketId()).orElse(null));
        }
        if (customerDTO.getDivisionAddressId() != null) {
            customer.setDivisionAddress(divisionRepository.findById(customerDTO.getDivisionAddressId()).orElse(null));
        }
        if (customerDTO.getDistrictId() != null) {
            customer.setDistrict(districtRepository.findById(customerDTO.getDistrictId()).orElse(null));
        }
        if (customerDTO.getUpazilaId() != null) {
            customer.setUpazila(upazilaRepository.findById(customerDTO.getUpazilaId()).orElse(null));
        }
        if (customerDTO.getThanaId() != null) {
            customer.setThana(thanaRepository.findById(customerDTO.getThanaId()).orElse(null));
        }

        customer.setHouseNo(customerDTO.getHouseNo());
        customer.setRoadNo(customerDTO.getRoadNo());
        customer.setAddressLine1(customerDTO.getAddressLine1());
        customer.setAddressLine2(customerDTO.getAddressLine2());
        customer.setProfilePicture(customerDTO.getProfilePicture());
        customer.setApprovedStatus(customerDTO.getApprovedStatus() != null ? customerDTO.getApprovedStatus() : ApprovalStatus.PROGRESS);
        customer.setApprovedDate(customerDTO.getApprovedDate());

        if (customerDTO.getApprovedById() != null) {
            customer.setApprovedBy(userRepository.findById(customerDTO.getApprovedById()).orElse(null));
        }

        customer.setStatus(customerDTO.getStatus() != null ? customerDTO.getStatus() : true);
        return customer;
    }
}