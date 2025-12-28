package com.asg.hb.reportEngine.template;

import com.asg.hb.reportEngine.generator.ReportGeneratorService;
import com.asg.hb.reportEngine.template.dto.ReportTemplateDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/admin/report-templates")
public class ReportTemplateController {

    private static final Logger logger = LoggerFactory.getLogger(ReportTemplateController.class);

    @Autowired
    private ReportTemplateService reportTemplateService;

    @Autowired
    private ReportGeneratorService reportGeneratorService;

    /**
     * Show report template management page
     */
    @GetMapping
    public String showTemplatesPage(Model model) {
        model.addAttribute("pageTitle", "Report Template Management");
        model.addAttribute("templates", reportTemplateService.getAllTemplates());
        return "reportEngine/report_templates";
    }

    /**
     * Show create template form
     */
    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("pageTitle", "Create Report Template");
        return "reportEngine/create_template";
    }

    /**
     * Show edit template form
     */
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        try {
            ReportTemplateDTO template = reportTemplateService.getTemplateById(id);
            model.addAttribute("pageTitle", "Edit Report Template");
            model.addAttribute("template", template);
            return "reportEngine/edit_template";
        } catch (Exception e) {
            logger.error("Error loading template for edit: ", e);
            model.addAttribute("error", "Template not found");
            return "redirect:/admin/report-templates";
        }
    }

    /**
     * Create new report template
     */
    @PostMapping
    @ResponseBody
    public ResponseEntity<?> createTemplate(@RequestBody ReportTemplateDTO templateDTO) {
        try {
            logger.info("Creating template: {}", templateDTO.getReportName());

            // Validate required fields
            if (templateDTO.getReportName() == null || templateDTO.getReportName().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Report name is required"));
            }

            if (templateDTO.getReportTitle() == null || templateDTO.getReportTitle().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Report title is required"));
            }

            if (templateDTO.getSqlQuery() == null || templateDTO.getSqlQuery().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "SQL query is required"));
            }

            ReportTemplateDTO created = reportTemplateService.createTemplate(templateDTO);
            logger.info("Template created successfully with ID: {}", created.getId());

            return ResponseEntity.ok(created);
        } catch (Exception e) {
            logger.error("Error creating template: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Update existing report template
     */
    @PutMapping("/{id}")
    @ResponseBody
    public ResponseEntity<?> updateTemplate(@PathVariable Long id, @RequestBody ReportTemplateDTO templateDTO) {
        try {
            logger.info("Updating template ID: {}", id);
            templateDTO.setId(id);
            ReportTemplateDTO updated = reportTemplateService.updateTemplate(templateDTO);
            logger.info("Template updated successfully");
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            logger.error("Error updating template: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Delete report template
     */
    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteTemplate(@PathVariable Long id) {
        try {
            logger.info("Deleting template ID: {}", id);
            reportTemplateService.deleteTemplate(id);
            logger.info("Template deleted successfully");
            return ResponseEntity.ok(Map.of("message", "Template deleted successfully"));
        } catch (Exception e) {
            logger.error("Error deleting template: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Generate all files for a template
     */
    @PostMapping("/{id}/generate")
    @ResponseBody
    public ResponseEntity<?> generateFiles(@PathVariable Long id) {
        try {
            logger.info("Generating files for template ID: {}", id);
            Map<String, String> generatedFiles = reportGeneratorService.generateAllFiles(id);
            logger.info("Files generated successfully");
            return ResponseEntity.ok(Map.of(
                    "message", "Files generated successfully",
                    "files", generatedFiles
            ));
        } catch (Exception e) {
            logger.error("Error generating files: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Test report generation
     */
    @GetMapping("/{id}/test")
    public String testReport(@PathVariable Long id, Model model) {
        try {
            ReportTemplateDTO template = reportTemplateService.getTemplateById(id);
            model.addAttribute("pageTitle", "Test Report - " + template.getReportTitle());
            model.addAttribute("template", template);
            return "reportEngine/test_report";
        } catch (Exception e) {
            logger.error("Error loading template for test: ", e);
            model.addAttribute("error", "Template not found");
            return "redirect:/admin/report-templates";
        }
    }
}