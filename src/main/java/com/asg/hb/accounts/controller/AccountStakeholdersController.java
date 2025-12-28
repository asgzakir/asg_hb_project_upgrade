package com.asg.hb.accounts.controller;

import com.asg.hb.accounts.repository.AccountPolicyChartOfAccountsRepository;
import com.asg.hb.accounts.service.AccountStakeholdersService;
import com.asg.hb.accounts.service.ChartOfAccountsService;
import com.asg.hb.admin.model.User;
import com.asg.hb.admin.repository.UserRepository;
import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.accounts.dto.AccountStakeholdersDTO;
import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.sales.dto.SetupCustomerSubTypesDTO;
import com.asg.hb.sales.service.*;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Controller
@RequestMapping("/accounts/account-stakeholders/{partyType}")
public class AccountStakeholdersController extends BasePermissionController {

    private static final String BASE_URL = "/accounts/account-stakeholders/";
    private static final String VIEW_NAME = "accounts/accountStakeholdersPage";

    private final AccountStakeholdersService accountStakeholdersService;
    private final SetupDivisionsService divisionService;
    private final SetupAreasService areaService;
    private final SetupMarketsService marketService;
    private final SetupDistrictsService districtService;
    private final SetupUpazilasService upazilaService;
    private final SetupThanasService thanaService;
    private final SetupCustomerTypesService customerTypeService;
    private final SetupCustomerSubTypesService customerSubTypeService;
    private final UserRepository userRepository;
    private final ChartOfAccountsService chartOfAccountsService;
    private final AccountPolicyChartOfAccountsRepository accountPolicyChartOfAccountsRepository;

    @Value("${file.upload.customer-images-dir:uploads/customer-images}")
    private String uploadDir;

    public AccountStakeholdersController(MenuPermissionService menuPermissionService,
                                         AccountStakeholdersService accountStakeholdersService,
                                         SetupDivisionsService divisionService,
                                         SetupAreasService areaService,
                                         SetupMarketsService marketService,
                                         SetupDistrictsService districtService,
                                         SetupUpazilasService upazilaService,
                                         SetupThanasService thanaService,
                                         SetupCustomerTypesService customerTypeService,
                                         SetupCustomerSubTypesService customerSubTypeService,
                                         UserRepository userRepository,
                                         ChartOfAccountsService chartOfAccountsService,
                                         AccountPolicyChartOfAccountsRepository accountPolicyChartOfAccountsRepository) {
        super(menuPermissionService);
        this.accountStakeholdersService = accountStakeholdersService;
        this.divisionService = divisionService;
        this.areaService = areaService;
        this.marketService = marketService;
        this.districtService = districtService;
        this.upazilaService = upazilaService;
        this.thanaService = thanaService;
        this.customerTypeService = customerTypeService;
        this.customerSubTypeService = customerSubTypeService;
        this.userRepository = userRepository;
        this.chartOfAccountsService = chartOfAccountsService;
        this.accountPolicyChartOfAccountsRepository = accountPolicyChartOfAccountsRepository;
    }

    @GetMapping
    public String listStakeholders(@PathVariable String partyType,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   Model model,
                                   Authentication authentication) {
        // Validate and get business party types
        List<String> businessPartyTypes = getBusinessPartyTypes(partyType);
        if (businessPartyTypes.isEmpty()) {
            model.addAttribute("errorMessage", "Invalid party type: " + partyType);
            return "error/404";
        }

        // Check permissions
        String menuUrl = BASE_URL + partyType;
        if (!checkViewPermission(menuUrl, authentication, model)) {
            return "error/403";
        }

        // Get current user's approve/reject permissions
        User currentUser = getCurrentUser(authentication);
        boolean canApprove = currentUser != null && currentUser.isCanApprove();
        boolean canReject = currentUser != null && currentUser.isCanReject();

        // Get paginated stakeholders
        Page<AccountStakeholdersDTO> stakeholderPage =
                accountStakeholdersService.getAllCustomersDTOPaginatedType(businessPartyTypes, page, size);

        // Get chart of accounts based on party type
        List<String> voucherTypes = getVoucherTypesForPartyType(partyType);
        List<Map<String, Object>> chartOfAccountsList =
                accountPolicyChartOfAccountsRepository.findChartOfAccountsDetailsByVoucherTypeIn(voucherTypes);

        // Add attributes to model
        model.addAttribute("customerPage", stakeholderPage);
        model.addAttribute("canApprove", canApprove);
        model.addAttribute("canReject", canReject);
        model.addAttribute("partyType", partyType);
        model.addAttribute("partyTypeConfig", getPartyTypeConfig(partyType));
        model.addAttribute("chartOfAccountsList", chartOfAccountsList);
        addCommonModelAttributes(model, stakeholderPage, page, size);
        addPaginationToModel(model, stakeholderPage, page, size);

        return VIEW_NAME;
    }

    @GetMapping("/chart-of-accounts-by-type/{businessPartyType}")
    @ResponseBody
    public List<Map<String, Object>> getChartOfAccountsByBusinessPartyType(@PathVariable String businessPartyType) {
        List<String> voucherTypes = switch (businessPartyType) {
            case "CUS" -> List.of("Customer Journal");
            case "VEN" -> List.of("Vendor Journal");
            case "NCUS" -> List.of("Non Customer Journal");
            case "EMP" -> List.of("Employee Journal");
            default -> List.of();
        };
        return accountPolicyChartOfAccountsRepository.findChartOfAccountsDetailsByVoucherTypeIn(voucherTypes);
    }

    @PostMapping("/save")
    public String saveStakeholder(@PathVariable String partyType,
                                  @Valid @ModelAttribute("customer") AccountStakeholdersDTO dto,
                                  BindingResult bindingResult,
                                  @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                                  @RequestParam(value = "chartOfAccountsIds", required = false) List<Long> chartOfAccountsIds,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  RedirectAttributes redirectAttributes,
                                  Authentication authentication) {
        // Validate party type
        List<String> businessPartyTypes = getBusinessPartyTypes(partyType);
        if (businessPartyTypes.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid party type");
            return buildRedirectUrl(BASE_URL + partyType, page, size);
        }

        // Check for validation errors
        if (bindingResult.hasErrors()) {
            StringBuilder errorMsg = new StringBuilder("Validation errors: ");
            bindingResult.getFieldErrors().forEach(error ->
                    errorMsg.append(error.getField())
                            .append(" - ")
                            .append(error.getDefaultMessage())
                            .append("; ")
            );
            redirectAttributes.addFlashAttribute("errorMessage", errorMsg.toString());
            return buildRedirectUrl(BASE_URL + partyType, page, size);
        }

        String menuUrl = BASE_URL + partyType;
        String entityName = getPartyTypeConfig(partyType).getSingularName().toLowerCase();

        try {
            // Handle image upload
            if (imageFile != null && !imageFile.isEmpty()) {
                String fileName = saveImage(imageFile);
                dto.setProfilePicture(fileName);
            } else if (dto.getId() != null) {
                // Keep existing image for updates if no new image provided
                AccountStakeholdersDTO existingCustomer = accountStakeholdersService.getCustomerDTOById(dto.getId());
                dto.setProfilePicture(existingCustomer.getProfilePicture());
            }

            // Set default business party type if not provided
            if (dto.getBusinessPartyType() == null || dto.getBusinessPartyType().isEmpty()) {
                dto.setBusinessPartyType(getDefaultBusinessPartyType(partyType));
            }

            // Clear customer type and sub type if business party type is CUS, EMP, or VEN
            if ("CUS".equals(dto.getBusinessPartyType()) ||
                    "EMP".equals(dto.getBusinessPartyType()) ||
                    "VEN".equals(dto.getBusinessPartyType())) {
                dto.setCustomerTypeId(null);
                dto.setCustomerSubTypeId(null);
            }

            // Set chart of accounts IDs
            dto.setChartOfAccountsIds(chartOfAccountsIds);

            if (dto.getId() == null) {
                if (!checkCreatePermission(menuUrl, authentication, redirectAttributes, entityName)) {
                    return buildRedirectUrl(BASE_URL + partyType, page, size);
                }

                accountStakeholdersService.createCustomer(dto);
                redirectAttributes.addFlashAttribute("successMessage",
                        getPartyTypeConfig(partyType).getSingularName() + " created successfully!");
            } else {
                if (!checkEditPermission(menuUrl, authentication, redirectAttributes, entityName)) {
                    return buildRedirectUrl(BASE_URL + partyType, page, size);
                }

                accountStakeholdersService.updateCustomer(dto.getId(), dto);
                redirectAttributes.addFlashAttribute("successMessage",
                        getPartyTypeConfig(partyType).getSingularName() + " updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(BASE_URL + partyType, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteStakeholder(@PathVariable String partyType,
                                    @PathVariable Long id,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size,
                                    RedirectAttributes redirectAttributes,
                                    Authentication authentication) {
        String menuUrl = BASE_URL + partyType;
        String entityName = getPartyTypeConfig(partyType).getSingularName().toLowerCase();

        if (!checkDeletePermission(menuUrl, authentication, redirectAttributes, entityName)) {
            return buildRedirectUrl(BASE_URL + partyType, page, size);
        }

        try {
            // Get stakeholder to delete image file
            AccountStakeholdersDTO stakeholder = accountStakeholdersService.getCustomerDTOById(id);
            if (stakeholder.getProfilePicture() != null && !stakeholder.getProfilePicture().isEmpty()) {
                deleteImage(stakeholder.getProfilePicture());
            }

            accountStakeholdersService.deleteCustomer(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    getPartyTypeConfig(partyType).getSingularName() + " deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(BASE_URL + partyType, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public AccountStakeholdersDTO viewStakeholder(@PathVariable Long id) {
        return accountStakeholdersService.getCustomerDTOById(id);
    }

    @PostMapping("/approve/{id}")
    public String approveStakeholder(@PathVariable String partyType,
                                     @PathVariable Long id,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     Authentication authentication,
                                     RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isCanApprove()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to approve " + partyType + ".");
            return buildRedirectUrl(BASE_URL + partyType, page, size);
        }

        try {
            Long userId = currentUser.getId();
            accountStakeholdersService.approveCustomer(id, userId);
            redirectAttributes.addFlashAttribute("successMessage",
                    getPartyTypeConfig(partyType).getSingularName() + " approved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(BASE_URL + partyType, page, size);
    }

    @PostMapping("/reject/{id}")
    public String rejectStakeholder(@PathVariable String partyType,
                                    @PathVariable Long id,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size,
                                    RedirectAttributes redirectAttributes,
                                    Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isCanReject()) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "You don't have permission to reject " + partyType + ".");
            return buildRedirectUrl(BASE_URL + partyType, page, size);
        }

        try {
            accountStakeholdersService.rejectCustomer(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    getPartyTypeConfig(partyType).getSingularName() + " rejected!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(BASE_URL + partyType, page, size);
    }

    @GetMapping("/by-division/{divisionId}")
    @ResponseBody
    public List<AccountStakeholdersDTO> getStakeholdersByDivision(@PathVariable Long divisionId) {
        return accountStakeholdersService.getCustomersByDivisionId(divisionId);
    }

    @GetMapping("/by-area/{areaId}")
    @ResponseBody
    public List<AccountStakeholdersDTO> getStakeholdersByArea(@PathVariable Long areaId) {
        return accountStakeholdersService.getCustomersByAreaId(areaId);
    }

    @GetMapping("/by-market/{marketId}")
    @ResponseBody
    public List<AccountStakeholdersDTO> getStakeholdersByMarket(@PathVariable Long marketId) {
        return accountStakeholdersService.getCustomersByMarketId(marketId);
    }

    @GetMapping("/customer-sub-types/{customerTypeId}")
    @ResponseBody
    public List<SetupCustomerSubTypesDTO> getCustomerSubTypesByCustomerTypeId(@PathVariable Long customerTypeId) {
        return customerSubTypeService.getActiveSetupCustomerSubTypesByCustomerTypeId(customerTypeId);
    }

    @GetMapping("/chart-of-accounts/{voucherType}")
    @ResponseBody
    public List<Map<String, Object>> getChartOfAccountsByVoucherType(@PathVariable List<String> voucherTypes) {
        return accountPolicyChartOfAccountsRepository.findChartOfAccountsDetailsByVoucherTypeIn(voucherTypes);
    }

    // ==================== HELPER METHODS ====================

    private List<String> getBusinessPartyTypes(String partyType) {
        return switch (partyType.toLowerCase()) {
            case "customers" -> List.of("CUS");
            case "non-customers" -> List.of("NCUS", "EMP");
            case "vendors" -> List.of("VEN");
            default -> List.of();
        };
    }

    private String getDefaultBusinessPartyType(String partyType) {
        return switch (partyType.toLowerCase()) {
            case "customers" -> "CUS";
            case "non-customers" -> "NCUS";
            case "vendors" -> "VEN";
            default -> "CUS";
        };
    }

    private List<String> getVoucherTypesForPartyType(String partyType) {
        return switch (partyType.toLowerCase()) {
            case "customers" -> List.of("Customer Journal");
            case "vendors" -> List.of("Vendor Journal");
            case "non-customers" -> List.of("Non Customer Journal", "Employee Journal");
            default -> List.of();
        };
    }

    private PartyTypeConfig getPartyTypeConfig(String partyType) {
        return switch (partyType.toLowerCase()) {
            case "customers" -> new PartyTypeConfig(
                    "Customers",
                    "Customer",
                    List.of(new BusinessPartyOption("CUS", "Customer")),
                    false
            );
            case "non-customers" -> new PartyTypeConfig(
                    "Non Customers",
                    "Non Customer",
                    List.of(
                            new BusinessPartyOption("NCUS", "Non Customer"),
                            new BusinessPartyOption("EMP", "Employee")
                    ),
                    true
            );
            case "vendors" -> new PartyTypeConfig(
                    "Vendors",
                    "Vendor",
                    List.of(new BusinessPartyOption("VEN", "Vendor")),
                    false
            );
            default -> new PartyTypeConfig(
                    "Stakeholders",
                    "Stakeholder",
                    List.of(new BusinessPartyOption("CUS", "Customer")),
                    false
            );
        };
    }

    private void addCommonModelAttributes(Model model, Page<AccountStakeholdersDTO> page,
                                          int currentPage, int size) {
        model.addAttribute("divisions", divisionService.getAllSetupDivisionsDTO());
        model.addAttribute("areas", areaService.getAllSetupAreasDTO());
        model.addAttribute("markets", marketService.getAllSetupMarketsDTO());
        model.addAttribute("districts", districtService.getAllSetupDistrictsDTO());
        model.addAttribute("upazilas", upazilaService.getAllSetupUpazilasDTO());
        model.addAttribute("thanas", thanaService.getAllSetupThanasDTO());
        model.addAttribute("customerTypes", customerTypeService.getActiveSetupCustomerTypesDTO());
        model.addAttribute("customerSubTypes", customerSubTypeService.getActiveSetupCustomerSubTypesDTO());
    }

    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userRepository.findByUsername(username).orElse(null);
    }

    private String saveImage(MultipartFile file) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : "";
        String fileName = UUID.randomUUID() + extension;

        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return fileName;
    }

    private void deleteImage(String fileName) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(fileName);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            System.err.println("Error deleting image file: " + e.getMessage());
        }
    }

    // ==================== INNER CLASSES ====================

    @Data
    @AllArgsConstructor
    public static class PartyTypeConfig {
        private String pluralName;
        private String singularName;
        private List<BusinessPartyOption> businessPartyOptions;
        private boolean showTypeSubTypeFields;
    }

    @Data
    @AllArgsConstructor
    public static class BusinessPartyOption {
        private String value;
        private String label;
    }
}