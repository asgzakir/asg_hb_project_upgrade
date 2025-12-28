package com.asg.hb.accounts.reports;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/reports/chart_of_accounts")
public class ChartOfAccountsReportController {

    @Autowired
    private ChartOfAccountsReportService chartOfAccountsReportService;

    /**
     * templates/accounts/reports/chart_of_accounts_report.html
     * Show report selection page
     */
    @GetMapping
    public String showReportPage(Model model) {
        model.addAttribute("pageTitle", "Chart of Accounts Report");
        return "accounts/reports/chart_of_accounts_report";
    }

    /**
     * Generate Chart of Accounts Report as PDF
     */
    @GetMapping("/pdf")
    public ResponseEntity<byte[]> generateChartOfAccountsPdf(
            @RequestParam(value = "title", required = false, defaultValue = "Chart of Accounts Report") String title) {
        try {
            byte[] pdfBytes = chartOfAccountsReportService.generateChartOfAccountsReportPdf(title);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("inline", "chart_of_accounts_report.pdf");
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Download Chart of Accounts Report as PDF
     */
    @GetMapping("/pdf/download")
    public ResponseEntity<byte[]> downloadChartOfAccountsPdf(
            @RequestParam(value = "title", required = false, defaultValue = "Chart of Accounts Report") String title) {
        try {
            byte[] pdfBytes = chartOfAccountsReportService.generateChartOfAccountsReportPdf(title);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "chart_of_accounts_report.pdf");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Download Chart of Accounts Report as Excel
     */
    @GetMapping("/excel")
    public ResponseEntity<byte[]> downloadChartOfAccountsExcel(
            @RequestParam(value = "title", required = false, defaultValue = "Chart of Accounts Report") String title) {
        try {
            byte[] excelBytes = chartOfAccountsReportService.generateChartOfAccountsReportExcel(title);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", "chart_of_accounts_report.xlsx");

            return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}