package com.asg.hb.reportEngine.generator;

import com.asg.hb.reportEngine.template.*;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.export.ooxml.JRXlsxExporter;
import net.sf.jasperreports.export.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.io.*;
import java.sql.Connection;
import java.util.Map;

@Service
public class DynamicReportService {

    private static final Logger logger = LoggerFactory.getLogger(DynamicReportService.class);

    @Autowired
    private DataSource dataSource;

    @Autowired
    private ReportTemplateRepository reportTemplateRepository;

    /**
     * Generate report dynamically based on template ID
     */
    public byte[] generateReport(Long templateId, Map<String, Object> parameters, String format) throws Exception {
        ReportTemplate template = reportTemplateRepository.findById(templateId)
                .orElseThrow(() -> new Exception("Report template not found with ID: " + templateId));

        logger.info("Generating {} report for template: {}", format, template.getReportName());

        String jrxmlPath = "reports/" + template.getReportName() + ".jrxml";

        try (Connection connection = dataSource.getConnection();
             InputStream inputStream = getClass().getClassLoader().getResourceAsStream(jrxmlPath)) {

            if (inputStream == null) {
                throw new FileNotFoundException("JRXML file not found: " + jrxmlPath);
            }

            JasperReport jasperReport = JasperCompileManager.compileReport(inputStream);
            JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, connection);

            return switch (format.toLowerCase()) {
                case "pdf" -> JasperExportManager.exportReportToPdf(jasperPrint);
                case "excel" -> exportToExcel(jasperPrint);
                default -> throw new Exception("Unsupported format: " + format);
            };
        }
    }

    /**
     * Export JasperPrint to Excel
     */
    private byte[] exportToExcel(JasperPrint jasperPrint) throws Exception {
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
        return outputStream.toByteArray();
    }
}