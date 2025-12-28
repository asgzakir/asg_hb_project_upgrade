package com.asg.hb.accounts_previous.reports;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/reports/accounts")
public class AccountLedgerReportController {

    @Autowired
    private AccountLedgerReportService accountLedgerReportService;

    /**
     * templates/accounts/reports/account_ledger_report.html
     * Show report selection page
     */
    @GetMapping
    public String showReportPage(Model model) {
        model.addAttribute("pageTitle", "Reports");
        return "accounts/reports/account_ledger_report";
    }

    /**
     * Generate Account Ledger Report as PDF
     */
    @GetMapping("/account-ledger/pdf")
    public ResponseEntity<byte[]> generateAccountLedgerPdf(
            @RequestParam(value = "title", required = false, defaultValue = "Account Ledger Report") String title) {
        try {
            byte[] pdfBytes = accountLedgerReportService.generateAccountLedgerReportPdf(title);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("inline", "account_ledger_report.pdf");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Download Account Ledger Report as PDF
     */
    @GetMapping("/account-ledger/pdf/download")
    public ResponseEntity<byte[]> downloadAccountLedgerPdf(
            @RequestParam(value = "title", required = false, defaultValue = "Account Ledger Report") String title) {
        try {
            byte[] pdfBytes = accountLedgerReportService.generateAccountLedgerReportPdf(title);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "account_ledger_report.pdf");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Download Account Ledger Report as Excel
     */
    @GetMapping("/account-ledger/excel")
    public ResponseEntity<byte[]> downloadAccountLedgerExcel(
            @RequestParam(value = "title", required = false, defaultValue = "Account Ledger Report") String title) {
        try {
            byte[] excelBytes = accountLedgerReportService.generateAccountLedgerReportExcel(title);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "account_ledger_report.xlsx");

            return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}