package com.asg.hb.accounts.controller;

import com.asg.hb.accounts.dto.AccountJournalEntryDTO;
import com.asg.hb.accounts.dto.ChartOfAccountsDTO;
import com.asg.hb.accounts.service.AccountJournalEntryService;
import com.asg.hb.accounts.service.AccountStakeholdersService;
import com.asg.hb.accounts.service.ChartOfAccountsService;
import com.asg.hb.admin.model.User;
import com.asg.hb.admin.repository.UserRepository;
import com.asg.hb.admin.service.MenuPermissionService;
import com.asg.hb.common.controller.BasePermissionController;
import com.asg.hb.sales.service.SetupAreasService;
import com.asg.hb.sales.service.SetupDivisionsService;
import com.asg.hb.sales.service.SetupMarketsService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/accounts/journal-entries")
public class AccountJournalEntryController extends BasePermissionController {

    private static final String BASE_URL = "/accounts/journal-entries";
    private static final String VIEW_NAME = "accounts/accountJournalEntryPage";

    private final AccountJournalEntryService journalEntryService;
    private final ChartOfAccountsService chartOfAccountsService;
    private final AccountStakeholdersService stakeholdersService;
    private final SetupDivisionsService divisionsService;
    private final SetupAreasService areasService;
    private final SetupMarketsService marketsService;
    private final UserRepository userRepository;

    public AccountJournalEntryController(MenuPermissionService menuPermissionService,
                                         AccountJournalEntryService journalEntryService,
                                         ChartOfAccountsService chartOfAccountsService,
                                         AccountStakeholdersService stakeholdersService,
                                         SetupDivisionsService divisionsService,
                                         SetupAreasService areasService,
                                         SetupMarketsService marketsService,
                                         UserRepository userRepository) {
        super(menuPermissionService);
        this.journalEntryService = journalEntryService;
        this.chartOfAccountsService = chartOfAccountsService;
        this.stakeholdersService = stakeholdersService;
        this.divisionsService = divisionsService;
        this.areasService = areasService;
        this.marketsService = marketsService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String listJournalEntries(@RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) String entryType,
                                     @RequestParam(required = false) String status,
                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                     @RequestParam(required = false) Integer stakeholderId,
                                     Model model,
                                     Authentication authentication) {

        if (!checkViewPermission(BASE_URL, authentication, model)) {
            return "error/403";
        }

        // Get current user's permissions
        User currentUser = getCurrentUser(authentication);
        boolean canApprove = currentUser != null && currentUser.isCanApprove();
        boolean canReject = currentUser != null && currentUser.isCanReject();

        // Get paginated journal entries
        Page<AccountJournalEntryDTO> journalEntryPage;
        if (entryType != null || status != null || startDate != null || endDate != null || stakeholderId != null) {
            journalEntryPage = journalEntryService.searchJournalEntries(
                    entryType, status, startDate, endDate, stakeholderId, page, size
            );
        } else {
            journalEntryPage = journalEntryService.getAllJournalEntriesPaginated(page, size);
        }

        // Add attributes to model
        model.addAttribute("journalEntryPage", journalEntryPage);
        model.addAttribute("canApprove", canApprove);
        model.addAttribute("canReject", canReject);
        model.addAttribute("entryTypes", getEntryTypes());
        model.addAttribute("statusList", getStatusList());

        // Search parameters
        model.addAttribute("searchEntryType", entryType);
        model.addAttribute("searchStatus", status);
        model.addAttribute("searchStartDate", startDate);
        model.addAttribute("searchEndDate", endDate);
        model.addAttribute("searchStakeholderId", stakeholderId);

        addCommonModelAttributes(model);
        addPaginationToModel(model, journalEntryPage, page, size);

        return VIEW_NAME;
    }

    @PostMapping("/save")
    public String saveJournalEntry(@Valid @ModelAttribute("journalEntry") AccountJournalEntryDTO dto,
                                   BindingResult bindingResult,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   RedirectAttributes redirectAttributes,
                                   Authentication authentication) {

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
            return buildRedirectUrl(BASE_URL, page, size);
        }

        try {
            if (dto.getId() == null) {
                if (!checkCreatePermission(BASE_URL, authentication, redirectAttributes, "journal entry")) {
                    return buildRedirectUrl(BASE_URL, page, size);
                }

                journalEntryService.createJournalEntry(dto);
                redirectAttributes.addFlashAttribute("successMessage", "Journal entry created successfully!");
            } else {
                if (!checkEditPermission(BASE_URL, authentication, redirectAttributes, "journal entry")) {
                    return buildRedirectUrl(BASE_URL, page, size);
                }

                journalEntryService.updateJournalEntry(Math.toIntExact(dto.getId()), dto);
                redirectAttributes.addFlashAttribute("successMessage", "Journal entry updated successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(BASE_URL, page, size);
    }

    @GetMapping("/delete/{id}")
    public String deleteJournalEntry(@PathVariable Integer id,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     RedirectAttributes redirectAttributes,
                                     Authentication authentication) {

        if (!checkDeletePermission(BASE_URL, authentication, redirectAttributes, "journal entry")) {
            return buildRedirectUrl(BASE_URL, page, size);
        }

        try {
            journalEntryService.deleteJournalEntry(id);
            redirectAttributes.addFlashAttribute("successMessage", "Journal entry deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(BASE_URL, page, size);
    }

    @GetMapping("/view/{id}")
    @ResponseBody
    public AccountJournalEntryDTO viewJournalEntry(@PathVariable Integer id) {
        return journalEntryService.getJournalEntryById(id);
    }

    @PostMapping("/post/{id}")
    public String postJournalEntry(@PathVariable Integer id,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser(authentication);

        try {
            Integer approverId = currentUser != null ? currentUser.getId().intValue() : null;
            journalEntryService.postJournalEntry(id, approverId);
            redirectAttributes.addFlashAttribute("successMessage", "Journal entry posted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(BASE_URL, page, size);
    }

    @PostMapping("/approve/{id}")
    public String approveJournalEntry(@PathVariable Integer id,
                                      @RequestParam(defaultValue = "0") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      Authentication authentication,
                                      RedirectAttributes redirectAttributes) {
        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isCanApprove()) {
            redirectAttributes.addFlashAttribute("errorMessage", "You don't have permission to approve journal entries.");
            return buildRedirectUrl(BASE_URL, page, size);
        }

        try {
            Integer approverId = currentUser.getId().intValue();
            journalEntryService.approveJournalEntry(id, approverId);
            redirectAttributes.addFlashAttribute("successMessage", "Journal entry approved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(BASE_URL, page, size);
    }

    @PostMapping("/reject/{id}")
    public String rejectJournalEntry(@PathVariable Integer id,
                                     @RequestParam(defaultValue = "0") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     RedirectAttributes redirectAttributes,
                                     Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isCanReject()) {
            redirectAttributes.addFlashAttribute("errorMessage", "You don't have permission to reject journal entries.");
            return buildRedirectUrl(BASE_URL, page, size);
        }

        try {
            journalEntryService.rejectJournalEntry(id);
            redirectAttributes.addFlashAttribute("successMessage", "Journal entry rejected!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(BASE_URL, page, size);
    }

    @PostMapping("/void/{id}")
    public String voidJournalEntry(@PathVariable Integer id,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   RedirectAttributes redirectAttributes,
                                   Authentication authentication) {
        User currentUser = getCurrentUser(authentication);

        if (currentUser == null || !currentUser.isCanApprove()) {
            redirectAttributes.addFlashAttribute("errorMessage", "You don't have permission to void journal entries.");
            return buildRedirectUrl(BASE_URL, page, size);
        }

        try {
            journalEntryService.voidJournalEntry(id);
            redirectAttributes.addFlashAttribute("successMessage", "Journal entry voided successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
            e.printStackTrace();
        }

        return buildRedirectUrl(BASE_URL, page, size);
    }

    @GetMapping("/generate-code/{entryType}")
    @ResponseBody
    public String generateCode(@PathVariable String entryType) {
        return journalEntryService.generateNextCode(entryType);
    }

    @GetMapping("/chart-of-accounts/level/{level}/parent/{parentId}")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getChartOfAccountsByLevel(
            @PathVariable Integer level,
            @PathVariable Integer parentId) {

        try {
            List<ChartOfAccountsDTO> accounts;

            if (parentId == 0) {
                accounts = chartOfAccountsService.getAccountsByLevel(level);
            } else {
                accounts = chartOfAccountsService.getAccountsByLevelAndParent(level, parentId);
            }

            // Convert to simplified Map structure for JSON response
            List<Map<String, Object>> response = accounts.stream().map(account -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", account.getId());
                map.put("accountCode", account.getAccountCode());
                map.put("accountName", account.getAccountName());
                map.put("level", account.getLevel());
                map.put("level1Id", account.getLevel1Id());
                map.put("level2Id", account.getLevel2Id());
                map.put("level3Id", account.getLevel3Id());
                map.put("level4Id", account.getLevel4Id());
                map.put("level5Id", account.getLevel5Id());
                map.put("hasChildren", account.getHasChildren() != null ? account.getHasChildren() : false);
                return map;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ArrayList<>());
        }
    }

    // ==================== HELPER METHODS ====================

    private List<EntryTypeOption> getEntryTypes() {
        return List.of(
                new EntryTypeOption("SALE", "Sale"),
                new EntryTypeOption("PURCHASE", "Purchase"),
                new EntryTypeOption("PAYMENT", "Payment"),
                new EntryTypeOption("RECEIPT", "Receipt"),
                new EntryTypeOption("GENERAL", "General"),
                new EntryTypeOption("JOURNAL", "Journal")
        );
    }

    private List<StatusOption> getStatusList() {
        return List.of(
                new StatusOption("DRAFT", "Draft"),
                new StatusOption("POSTED", "Posted"),
                new StatusOption("APPROVED", "Approved"),
                new StatusOption("REJECTED", "Rejected"),
                new StatusOption("VOID", "Void")
        );
    }

    private void addCommonModelAttributes(Model model) {
        model.addAttribute("stakeholders", stakeholdersService.getAllAccountStakeholdersDTO());
        model.addAttribute("divisions", divisionsService.getAllSetupDivisionsDTO());
        model.addAttribute("areas", areasService.getAllSetupAreasDTO());
        model.addAttribute("markets", marketsService.getAllSetupMarketsDTO());

        // Chart of Accounts - Level 1 (Account Ledger Types)
        model.addAttribute("accountLedgerTypes", chartOfAccountsService.getAccountsByLevel(1));
    }

    private User getCurrentUser(Authentication authentication) {
        String username = authentication.getName();
        return userRepository.findByUsername(username).orElse(null);
    }

    // ==================== INNER CLASSES ====================

    @Data
    @AllArgsConstructor
    public static class EntryTypeOption {
        private String value;
        private String label;
    }

    @Data
    @AllArgsConstructor
    public static class StatusOption {
        private String value;
        private String label;
    }
}