package com.asg.hb.reportEngine.generator;

import com.asg.hb.reportEngine.template.*;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.design.*;
import net.sf.jasperreports.engine.type.*;
import net.sf.jasperreports.engine.xml.JRXmlWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.awt.Color;
import java.nio.file.*;
import java.util.*;

@Service
public class ReportGeneratorService {

    private static final Logger logger = LoggerFactory.getLogger(ReportGeneratorService.class);

    @Autowired
    private DataSource dataSource;

    @Autowired
    private ReportTemplateRepository reportTemplateRepository;

    /**
     * Generate JRXML file dynamically
     */
    public String generateJRXML(ReportTemplate template) throws Exception {
        logger.info("Generating JRXML for report: {}", template.getReportName());

        JasperDesign jasperDesign = new JasperDesign();
        jasperDesign.setName(template.getReportName());

        // Set page orientation and dimensions
        if ("Landscape".equalsIgnoreCase(template.getPageOrientation())) {
            jasperDesign.setPageWidth(842);
            jasperDesign.setPageHeight(595);
            jasperDesign.setOrientation(OrientationEnum.LANDSCAPE);
            jasperDesign.setColumnWidth(802);
        } else {
            jasperDesign.setPageWidth(595);
            jasperDesign.setPageHeight(842);
            jasperDesign.setOrientation(OrientationEnum.PORTRAIT);
            jasperDesign.setColumnWidth(555);
        }

        jasperDesign.setLeftMargin(20);
        jasperDesign.setRightMargin(20);
        jasperDesign.setTopMargin(20);
        jasperDesign.setBottomMargin(20);

        // Add parameters
        JRDesignParameter titleParam = new JRDesignParameter();
        titleParam.setName("ReportTitle");
        titleParam.setValueClass(String.class);
        jasperDesign.addParameter(titleParam);

        for (ReportParameter param : template.getParameters()) {
            JRDesignParameter jrParam = new JRDesignParameter();
            jrParam.setName(param.getParameterName());
            jrParam.setValueClass(getJavaClass(param.getParameterType()));
            jasperDesign.addParameter(jrParam);
        }

        // Set query
        JRDesignQuery query = new JRDesignQuery();
        query.setText(template.getSqlQuery());
        jasperDesign.setQuery(query);

        // Add fields
        for (ReportField field : template.getFields()) {
            if (field.getShowInReport()) {
                JRDesignField jrField = new JRDesignField();
                jrField.setName(field.getFieldName());
                jrField.setValueClass(getJavaClass(field.getFieldType()));
                jasperDesign.addField(jrField);
            }
        }

        // Calculate X positions if not set or all are 0
        List<ReportField> visibleFields = template.getFields().stream()
                .filter(ReportField::getShowInReport)
                .sorted(Comparator.comparing(ReportField::getDisplayOrder))
                .toList();

        boolean needsPositionCalculation = visibleFields.stream()
                .allMatch(f -> f.getXPosition() == null || f.getXPosition() == 0);

        if (needsPositionCalculation && visibleFields.size() > 1) {
            int currentX = 0;
            for (ReportField field : visibleFields) {
                field.setXPosition(currentX);
                currentX += field.getColumnWidth();
            }
        }

        // Add bands
        addTitleBand(jasperDesign, template);
        addColumnHeaderBand(jasperDesign, template);
        addDetailBand(jasperDesign, template);
        addPageFooterBand(jasperDesign);
        addSummaryBand(jasperDesign);

        // Compile and save
        JasperReport jasperReport = JasperCompileManager.compileReport(jasperDesign);

        String jrxmlPath = "src/main/resources/" + template.getJrxmlPackageName() + "/" +
                template.getReportName() + ".jrxml";

        // Create directory if it doesn't exist
        Files.createDirectories(Paths.get(jrxmlPath).getParent());

        JRXmlWriter.writeReport(jasperReport, jrxmlPath, "UTF-8");

        logger.info("JRXML generated successfully at: {}", jrxmlPath);
        return jrxmlPath;
    }

    /**
     * Generate Java Controller file
     */
    public String generateJavaController(ReportTemplate template) throws Exception {
        logger.info("Generating Java Controller for: {}", template.getReportName());

        String className = toCamelCase(template.getReportName()) + "Controller";

        StringBuilder sb = new StringBuilder();
        sb.append("package ").append(template.getJavaPackageName()).append(";\n\n");
        sb.append("import com.asg.hb.reportEngine.generator.DynamicReportService;\n");
        sb.append("import org.springframework.beans.factory.annotation.Autowired;\n");
        sb.append("import org.springframework.http.*;\n");
        sb.append("import org.springframework.stereotype.Controller;\n");
        sb.append("import org.springframework.ui.Model;\n");
        sb.append("import org.springframework.web.bind.annotation.*;\n");
        sb.append("import java.util.HashMap;\n");
        sb.append("import java.util.Map;\n\n");

        sb.append("@Controller\n");
        sb.append("@RequestMapping(\"/reports/").append(template.getReportName()).append("\")\n");
        sb.append("public class ").append(className).append(" {\n\n");

        sb.append("    @Autowired\n");
        sb.append("    private DynamicReportService dynamicReportService;\n\n");

        sb.append("    @GetMapping\n");
        sb.append("    public String showReportPage(Model model) {\n");
        sb.append("        model.addAttribute(\"pageTitle\", \"").append(template.getReportTitle()).append("\");\n");
        sb.append("        return \"").append(template.getHtmlPackageName()).append("/")
                .append(template.getReportName()).append("\";\n");
        sb.append("    }\n\n");

        // Generate parameters
        StringBuilder paramString = new StringBuilder();
        for (ReportParameter param : template.getParameters()) {
            if (paramString.length() > 0) paramString.append(",\n            ");
            paramString.append("@RequestParam(value = \"").append(param.getParameterName())
                    .append("\", required = ").append(param.getIsRequired()).append(") ")
                    .append(getJavaTypeName(param.getParameterType())).append(" ")
                    .append(param.getParameterName());
        }

        // PDF View
        sb.append("    @GetMapping(\"/pdf\")\n");
        sb.append("    public ResponseEntity<byte[]> generatePdf(\n");
        sb.append("            @RequestParam(value = \"title\", required = false, defaultValue = \"")
                .append(template.getReportTitle()).append("\") String title");
        if (paramString.length() > 0) {
            sb.append(",\n            ").append(paramString);
        }
        sb.append(") {\n");
        sb.append("        try {\n");
        sb.append("            Map<String, Object> parameters = new HashMap<>();\n");
        sb.append("            parameters.put(\"ReportTitle\", title);\n");
        for (ReportParameter param : template.getParameters()) {
            sb.append("            parameters.put(\"").append(param.getParameterName())
                    .append("\", ").append(param.getParameterName()).append(");\n");
        }
        sb.append("            byte[] pdfBytes = dynamicReportService.generateReport(")
                .append(template.getId()).append("L, parameters, \"pdf\");\n");
        sb.append("            HttpHeaders headers = new HttpHeaders();\n");
        sb.append("            headers.setContentType(MediaType.APPLICATION_PDF);\n");
        sb.append("            headers.setContentDispositionFormData(\"inline\", \"")
                .append(template.getReportName()).append(".pdf\");\n");
        sb.append("            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);\n");
        sb.append("        } catch (Exception e) {\n");
        sb.append("            e.printStackTrace();\n");
        sb.append("            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);\n");
        sb.append("        }\n");
        sb.append("    }\n\n");

        // Excel Download
        sb.append("    @GetMapping(\"/excel\")\n");
        sb.append("    public ResponseEntity<byte[]> downloadExcel(\n");
        sb.append("            @RequestParam(value = \"title\", required = false, defaultValue = \"")
                .append(template.getReportTitle()).append("\") String title");
        if (paramString.length() > 0) {
            sb.append(",\n            ").append(paramString);
        }
        sb.append(") {\n");
        sb.append("        try {\n");
        sb.append("            Map<String, Object> parameters = new HashMap<>();\n");
        sb.append("            parameters.put(\"ReportTitle\", title);\n");
        for (ReportParameter param : template.getParameters()) {
            sb.append("            parameters.put(\"").append(param.getParameterName())
                    .append("\", ").append(param.getParameterName()).append(");\n");
        }
        sb.append("            byte[] excelBytes = dynamicReportService.generateReport(")
                .append(template.getId()).append("L, parameters, \"excel\");\n");
        sb.append("            HttpHeaders headers = new HttpHeaders();\n");
        sb.append("            headers.setContentType(MediaType.parseMediaType(\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet\"));\n");
        sb.append("            headers.setContentDispositionFormData(\"attachment\", \"")
                .append(template.getReportName()).append(".xlsx\");\n");
        sb.append("            return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);\n");
        sb.append("        } catch (Exception e) {\n");
        sb.append("            e.printStackTrace();\n");
        sb.append("            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);\n");
        sb.append("        }\n");
        sb.append("    }\n");
        sb.append("}\n");

        String javaPath = "src/main/java/" + template.getJavaPackageName().replace(".", "/") +
                "/" + className + ".java";
        Files.createDirectories(Paths.get(javaPath).getParent());
        Files.write(Paths.get(javaPath), sb.toString().getBytes());

        logger.info("Java Controller generated at: {}", javaPath);
        return javaPath;
    }

    /**
     * Generate HTML Template file
     */
    public String generateHTMLTemplate(ReportTemplate template) throws Exception {
        logger.info("Generating HTML Template for: {}", template.getReportName());

        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n");
        sb.append("<html xmlns:th=\"http://www.thymeleaf.org\"\n");
        sb.append("      xmlns:layout=\"http://www.ultraq.net.nz/thymeleaf/layout\"\n");
        sb.append("      layout:decorate=\"~{layouts/layout}\">\n");
        sb.append("<head>\n");
        sb.append("    <title th:text=\"${pageTitle}\">Reports</title>\n");
        sb.append("</head>\n");
        sb.append("<body>\n");
        sb.append("<div layout:fragment=\"content\">\n");
        sb.append("    <div id=\"content\" class=\"app-content\">\n");
        sb.append("        <div class=\"container mt-3\">\n");
        sb.append("            <div class=\"row\">\n");
        sb.append("                <div class=\"col-12\">\n");
        sb.append("                    <h2 class=\"mb-4\">\n");
        sb.append("                        <i class=\"fas fa-chart-bar\"></i> ")
                .append(template.getReportTitle()).append("\n");
        sb.append("                    </h2>\n");
        sb.append("                </div>\n");
        sb.append("            </div>\n\n");

        sb.append("            <div class=\"row\">\n");
        sb.append("                <div class=\"col-md-6 col-lg-4 mb-4\">\n");
        sb.append("                    <div class=\"card h-100 shadow-sm\">\n");
        sb.append("                        <div class=\"card-header bg-primary text-white\">\n");
        sb.append("                            <h5 class=\"card-title mb-0\">\n");
        sb.append("                                <i class=\"fas fa-file-alt\"></i> ")
                .append(template.getReportTitle()).append("\n");
        sb.append("                            </h5>\n");
        sb.append("                        </div>\n");
        sb.append("                        <div class=\"card-body\">\n");

        if (template.getDescription() != null) {
            sb.append("                            <p class=\"card-text\">")
                    .append(template.getDescription()).append("</p>\n\n");
        }

        sb.append("                            <div class=\"mb-3\">\n");
        sb.append("                                <label for=\"reportTitle\" class=\"form-label\">Report Title</label>\n");
        sb.append("                                <input type=\"text\" class=\"form-control\" id=\"reportTitle\"\n");
        sb.append("                                       value=\"").append(template.getReportTitle()).append("\">\n");
        sb.append("                            </div>\n\n");

        // Add parameter inputs
        for (ReportParameter param : template.getParameters()) {
            sb.append("                            <div class=\"mb-3\">\n");
            sb.append("                                <label for=\"").append(param.getParameterName())
                    .append("\" class=\"form-label\">").append(param.getParameterLabel());
            if (param.getIsRequired()) {
                sb.append(" <span class=\"text-danger\">*</span>");
            }
            sb.append("</label>\n");

            String inputType = getHtmlInputType(param.getParameterType());
            sb.append("                                <input type=\"").append(inputType)
                    .append("\" class=\"form-control\" id=\"").append(param.getParameterName()).append("\"");
            if (param.getIsRequired()) {
                sb.append(" required");
            }
            if (param.getDefaultValue() != null) {
                sb.append(" value=\"").append(param.getDefaultValue()).append("\"");
            }
            sb.append(">\n");
            sb.append("                            </div>\n\n");
        }

        sb.append("                        </div>\n");
        sb.append("                        <div class=\"card-footer bg-transparent\">\n");
        sb.append("                            <div class=\"d-grid gap-2\">\n");
        sb.append("                                <button type=\"button\" class=\"btn btn-danger\" onclick=\"viewPdf()\">\n");
        sb.append("                                    <i class=\"fas fa-file-pdf\"></i> View PDF\n");
        sb.append("                                </button>\n");
        sb.append("                                <button type=\"button\" class=\"btn btn-success\" onclick=\"downloadExcel()\">\n");
        sb.append("                                    <i class=\"fas fa-file-excel\"></i> Download Excel\n");
        sb.append("                                </button>\n");
        sb.append("                            </div>\n");
        sb.append("                        </div>\n");
        sb.append("                    </div>\n");
        sb.append("                </div>\n");
        sb.append("            </div>\n");
        sb.append("        </div>\n");
        sb.append("    </div>\n\n");

        // JavaScript
        sb.append("    <script>\n");
        sb.append("        function getParameters() {\n");
        sb.append("            const title = encodeURIComponent(document.getElementById('reportTitle').value);\n");
        sb.append("            let params = 'title=' + title;\n");
        for (ReportParameter param : template.getParameters()) {
            sb.append("            const ").append(param.getParameterName())
                    .append(" = document.getElementById('").append(param.getParameterName()).append("').value;\n");
            sb.append("            if (").append(param.getParameterName()).append(") {\n");
            sb.append("                params += '&").append(param.getParameterName())
                    .append("=' + encodeURIComponent(").append(param.getParameterName()).append(");\n");
            sb.append("            }\n");
        }
        sb.append("            return params;\n");
        sb.append("        }\n\n");

        sb.append("        function viewPdf() {\n");
        sb.append("            window.open('/reports/").append(template.getReportName())
                .append("/pdf?' + getParameters(), '_blank');\n");
        sb.append("        }\n\n");

        sb.append("        function downloadExcel() {\n");
        sb.append("            window.location.href = '/reports/").append(template.getReportName())
                .append("/excel?' + getParameters();\n");
        sb.append("        }\n");
        sb.append("    </script>\n");
        sb.append("</div>\n");
        sb.append("</body>\n");
        sb.append("</html>\n");

        String htmlPath = "src/main/resources/templates/" + template.getHtmlPackageName() +
                "/" + template.getReportName() + ".html";
        Files.createDirectories(Paths.get(htmlPath).getParent());
        Files.write(Paths.get(htmlPath), sb.toString().getBytes());

        logger.info("HTML Template generated at: {}", htmlPath);
        return htmlPath;
    }

    /**
     * Generate all files for a report template
     */
    public Map<String, String> generateAllFiles(Long templateId) throws Exception {
        ReportTemplate template = reportTemplateRepository.findById(templateId)
                .orElseThrow(() -> new Exception("Report template not found"));

        Map<String, String> generatedFiles = new HashMap<>();
        generatedFiles.put("jrxml", generateJRXML(template));
        generatedFiles.put("java", generateJavaController(template));
        generatedFiles.put("html", generateHTMLTemplate(template));

        return generatedFiles;
    }

    // Helper methods
    private void addTitleBand(JasperDesign design, ReportTemplate template) throws JRException {
        JRDesignBand titleBand = new JRDesignBand();
        titleBand.setHeight(60);

        JRDesignTextField titleField = new JRDesignTextField();
        titleField.setX(0);
        titleField.setY(10);
        titleField.setWidth(design.getColumnWidth());
        titleField.setHeight(30);
        titleField.setHorizontalTextAlign(HorizontalTextAlignEnum.CENTER);
        titleField.setVerticalTextAlign(VerticalTextAlignEnum.MIDDLE);
        JRDesignExpression titleExp = new JRDesignExpression();
        titleExp.setText("$P{ReportTitle}");
        titleField.setExpression(titleExp);

        JRDesignStyle titleStyle = new JRDesignStyle();
        titleStyle.setName("TitleStyle");
        titleStyle.setFontSize(18f);
        titleStyle.setBold(true);
        design.addStyle(titleStyle);
        titleField.setStyle(titleStyle);

        titleBand.addElement(titleField);

        JRDesignTextField dateField = new JRDesignTextField();
        dateField.setX(0);
        dateField.setY(40);
        dateField.setWidth(design.getColumnWidth());
        dateField.setHeight(15);
        dateField.setHorizontalTextAlign(HorizontalTextAlignEnum.CENTER);
        JRDesignExpression dateExp = new JRDesignExpression();
        dateExp.setText("\"Generated on: \" + new java.text.SimpleDateFormat(\"dd-MM-yyyy HH:mm:ss\").format(new java.util.Date())");
        dateField.setExpression(dateExp);

        titleBand.addElement(dateField);
        design.setTitle(titleBand);
    }

    private void addColumnHeaderBand(JasperDesign design, ReportTemplate template) throws JRException {
        JRDesignBand headerBand = new JRDesignBand();
        headerBand.setHeight(30);

        List<ReportField> visibleFields = template.getFields().stream()
                .filter(ReportField::getShowInReport)
                .sorted(Comparator.comparing(ReportField::getDisplayOrder))
                .toList();

        for (ReportField field : visibleFields) {
            JRDesignStaticText headerText = new JRDesignStaticText();
            headerText.setX(field.getXPosition());
            headerText.setY(0);
            headerText.setWidth(field.getColumnWidth());
            headerText.setHeight(30);
            headerText.setText(field.getFieldLabel());
            headerText.setMode(ModeEnum.OPAQUE);
            headerText.setBackcolor(Color.LIGHT_GRAY);
            headerText.setHorizontalTextAlign(getAlignment(field.getTextAlignment()));
            headerText.setVerticalTextAlign(VerticalTextAlignEnum.MIDDLE);

            JRDesignStyle headerStyle = new JRDesignStyle();
            headerStyle.setName("HeaderStyle_" + field.getFieldName());
            headerStyle.setBold(true);
            design.addStyle(headerStyle);
            headerText.setStyle(headerStyle);

            // Add box with border
            JRLineBox box = headerText.getLineBox();
            box.setLeftPadding(2);
            box.setRightPadding(2);
            box.getPen().setLineWidth(0.5f);
            box.getPen().setLineColor(Color.BLACK);

            headerBand.addElement(headerText);
        }

        design.setColumnHeader(headerBand);
    }

    private void addDetailBand(JasperDesign design, ReportTemplate template) throws JRException {
        JRDesignBand detailBand = new JRDesignBand();
        detailBand.setHeight(20);

        List<ReportField> visibleFields = template.getFields().stream()
                .filter(ReportField::getShowInReport)
                .sorted(Comparator.comparing(ReportField::getDisplayOrder))
                .toList();

        for (ReportField field : visibleFields) {
            JRDesignTextField textField = new JRDesignTextField();
            textField.setX(field.getXPosition());
            textField.setY(0);
            textField.setWidth(field.getColumnWidth());
            textField.setHeight(20);
            textField.setHorizontalTextAlign(getAlignment(field.getTextAlignment()));
            textField.setVerticalTextAlign(VerticalTextAlignEnum.MIDDLE);

            JRDesignExpression expression = new JRDesignExpression();
            expression.setText("$F{" + field.getFieldName() + "}");
            textField.setExpression(expression);

            if (field.getPattern() != null && !field.getPattern().isEmpty()) {
                textField.setPattern(field.getPattern());
            }

            // Add box with border
            JRLineBox box = textField.getLineBox();
            box.setLeftPadding(2);
            box.setRightPadding(2);
            box.getPen().setLineWidth(0.5f);
            box.getPen().setLineColor(Color.BLACK);

            detailBand.addElement(textField);
        }

        ((JRDesignSection) design.getDetailSection()).addBand(detailBand);
    }

    private void addPageFooterBand(JasperDesign design) throws JRException {
        JRDesignBand footerBand = new JRDesignBand();
        footerBand.setHeight(25);

        JRDesignTextField pageNumber = new JRDesignTextField();
        pageNumber.setX(design.getColumnWidth() - 100);
        pageNumber.setY(5);
        pageNumber.setWidth(100);
        pageNumber.setHeight(15);
        pageNumber.setHorizontalTextAlign(HorizontalTextAlignEnum.RIGHT);

        JRDesignExpression pageExp = new JRDesignExpression();
        pageExp.setText("\"Page \" + $V{PAGE_NUMBER} + \" of \" + $V{PAGE_NUMBER}");
        pageNumber.setExpression(pageExp);
        pageNumber.setEvaluationTime(EvaluationTimeEnum.REPORT);

        footerBand.addElement(pageNumber);
        design.setPageFooter(footerBand);
    }

    private void addSummaryBand(JasperDesign design) throws JRException {
        JRDesignBand summaryBand = new JRDesignBand();
        summaryBand.setHeight(30);

        JRDesignTextField totalRecords = new JRDesignTextField();
        totalRecords.setX(0);
        totalRecords.setY(10);
        totalRecords.setWidth(design.getColumnWidth());
        totalRecords.setHeight(20);
        totalRecords.setHorizontalTextAlign(HorizontalTextAlignEnum.RIGHT);

        JRDesignExpression totalExp = new JRDesignExpression();
        totalExp.setText("\"Total Records: \" + $V{REPORT_COUNT}");
        totalRecords.setExpression(totalExp);

        JRDesignStyle totalStyle = new JRDesignStyle();
        totalStyle.setName("SummaryStyle");
        totalStyle.setBold(true);
        design.addStyle(totalStyle);
        totalRecords.setStyle(totalStyle);

        summaryBand.addElement(totalRecords);
        design.setSummary(summaryBand);
    }

    private HorizontalTextAlignEnum getAlignment(String alignment) {
        return switch (alignment.toUpperCase()) {
            case "CENTER" -> HorizontalTextAlignEnum.CENTER;
            case "RIGHT" -> HorizontalTextAlignEnum.RIGHT;
            default -> HorizontalTextAlignEnum.LEFT;
        };
    }

    private Class<?> getJavaClass(String type) {
        return switch (type.toUpperCase()) {
            case "INTEGER" -> Integer.class;
            case "BIGDECIMAL", "DECIMAL" -> java.math.BigDecimal.class;
            case "DATE" -> java.util.Date.class;
            case "BOOLEAN" -> Boolean.class;
            default -> String.class;
        };
    }

    private String getJavaTypeName(String type) {
        return switch (type.toUpperCase()) {
            case "INTEGER" -> "Integer";
            case "BIGDECIMAL", "DECIMAL" -> "BigDecimal";
            case "DATE" -> "Date";
            case "BOOLEAN" -> "Boolean";
            default -> "String";
        };
    }

    private String getHtmlInputType(String type) {
        return switch (type.toUpperCase()) {
            case "INTEGER", "BIGDECIMAL", "DECIMAL" -> "number";
            case "DATE" -> "date";
            case "BOOLEAN" -> "checkbox";
            default -> "text";
        };
    }

    private String toCamelCase(String str) {
        String[] parts = str.split("_");
        StringBuilder camelCase = new StringBuilder();
        for (String part : parts) {
            camelCase.append(part.substring(0, 1).toUpperCase())
                    .append(part.substring(1).toLowerCase());
        }
        return camelCase.toString();
    }
}