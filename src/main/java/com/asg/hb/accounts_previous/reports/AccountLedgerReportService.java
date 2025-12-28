package com.asg.hb.accounts_previous.reports;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimpleXlsxReportConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

@Service
public class AccountLedgerReportService {

    private static final Logger logger = LoggerFactory.getLogger(AccountLedgerReportService.class);

    @Autowired
    private DataSource dataSource;

    /**
     * Compile and get JasperReport from JRXML file
     */
    private JasperReport getReport(String reportName) throws Exception {
        String path = "reports/" + reportName + ".jrxml";
        logger.info("Loading report from: {}", path);

        ClassPathResource resource = new ClassPathResource(path);

        if (!resource.exists()) {
            logger.error("Report file not found: {}", path);
            logger.error("Resource URL: {}", resource.getURL());
            throw new JRException("Report file not found: " + path);
        }

        logger.info("Report file found. Compiling...");

        try (InputStream inputStream = resource.getInputStream()) {
            JasperReport report = JasperCompileManager.compileReport(inputStream);
            logger.info("Report compiled successfully: {}", reportName);
            return report;
        }
    }

    /**
     * Generate PDF report
     */
    public byte[] generatePdfReport(String reportName, Map<String, Object> parameters) throws Exception {
        logger.info("Generating PDF report: {}", reportName);

        try (Connection connection = dataSource.getConnection()) {
            JasperReport jasperReport = getReport(reportName);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, connection);
            byte[] pdf = JasperExportManager.exportReportToPdf(jasperPrint);
            logger.info("PDF report generated successfully. Size: {} bytes", pdf.length);
            return pdf;
        }
    }

    /**
     * Generate Excel report
     */
    public byte[] generateExcelReport(String reportName, Map<String, Object> parameters) throws Exception {
        logger.info("Generating Excel report: {}", reportName);

        try (Connection connection = dataSource.getConnection()) {
            JasperReport jasperReport = getReport(reportName);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, connection);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            JRXlsxExporter exporter = new JRXlsxExporter();
            exporter.setExporterInput(new SimpleExporterInput(jasperPrint));
            exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(outputStream));

            SimpleXlsxReportConfiguration configuration = new SimpleXlsxReportConfiguration();
            configuration.setOnePagePerSheet(false);
            configuration.setRemoveEmptySpaceBetweenRows(true);
            configuration.setDetectCellType(true);
            configuration.setWhitePageBackground(false);
            exporter.setConfiguration(configuration);

            exporter.exportReport();

            byte[] excel = outputStream.toByteArray();
            logger.info("Excel report generated successfully. Size: {} bytes", excel.length);
            return excel;
        }
    }

    /**
     * Generate Account Ledger Report - PDF
     */
    public byte[] generateAccountLedgerReportPdf(String title) throws Exception {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("ReportTitle", title != null ? title : "Account Ledger Report");
        return generatePdfReport("account_ledger_report", parameters);
    }

    /**
     * Generate Account Ledger Report - Excel
     */
    public byte[] generateAccountLedgerReportExcel(String title) throws Exception {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("ReportTitle", title != null ? title : "Account Ledger Report");
        return generateExcelReport("account_ledger_report", parameters);
    }
}