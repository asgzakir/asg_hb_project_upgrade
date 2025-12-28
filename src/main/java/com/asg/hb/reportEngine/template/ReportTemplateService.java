package com.asg.hb.reportEngine.template;

import com.asg.hb.reportEngine.template.dto.ReportTemplateDTO;
import com.asg.hb.reportEngine.template.dto.ReportFieldDTO;
import com.asg.hb.reportEngine.template.dto.ReportParameterDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportTemplateService {

    @Autowired
    private ReportTemplateRepository reportTemplateRepository;

    /**
     * Get all report templates
     */
    public List<ReportTemplateDTO> getAllTemplates() {
        return reportTemplateRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get template by ID
     */
    public ReportTemplateDTO getTemplateById(Long id) {
        ReportTemplate template = reportTemplateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Template not found with ID: " + id));
        return convertToDTO(template);
    }

    /**
     * Create new template
     */
    @Transactional
    public ReportTemplateDTO createTemplate(ReportTemplateDTO dto) {
        // Check if report name already exists
        if (reportTemplateRepository.existsByReportName(dto.getReportName())) {
            throw new RuntimeException("Report template with name '" + dto.getReportName() + "' already exists");
        }

        ReportTemplate template = convertToEntity(dto);
        template = reportTemplateRepository.save(template);
        return convertToDTO(template);
    }

    /**
     * Update existing template
     */
    @Transactional
    public ReportTemplateDTO updateTemplate(ReportTemplateDTO dto) {
        ReportTemplate existing = reportTemplateRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Template not found with ID: " + dto.getId()));

        updateEntityFromDTO(existing, dto);
        existing = reportTemplateRepository.save(existing);
        return convertToDTO(existing);
    }

    /**
     * Delete template
     */
    @Transactional
    public void deleteTemplate(Long id) {
        reportTemplateRepository.deleteById(id);
    }

    /**
     * Convert Entity to DTO
     */
    private ReportTemplateDTO convertToDTO(ReportTemplate entity) {
        ReportTemplateDTO dto = new ReportTemplateDTO();
        dto.setId(entity.getId());
        dto.setReportName(entity.getReportName());
        dto.setReportTitle(entity.getReportTitle());
        dto.setDescription(entity.getDescription());
        dto.setSqlQuery(entity.getSqlQuery());
        dto.setJavaPackageName(entity.getJavaPackageName());
        dto.setJrxmlPackageName(entity.getJrxmlPackageName());
        dto.setHtmlPackageName(entity.getHtmlPackageName());
        dto.setPageOrientation(entity.getPageOrientation());
        dto.setPageWidth(entity.getPageWidth());
        dto.setPageHeight(entity.getPageHeight());
        dto.setIsActive(entity.getIsActive());

        // Convert fields
        if (entity.getFields() != null) {
            List<ReportFieldDTO> fieldDTOs = entity.getFields().stream()
                    .map(this::convertFieldToDTO)
                    .collect(Collectors.toList());
            dto.setFields(fieldDTOs);
        }

        // Convert parameters
        if (entity.getParameters() != null) {
            List<ReportParameterDTO> paramDTOs = entity.getParameters().stream()
                    .map(this::convertParameterToDTO)
                    .collect(Collectors.toList());
            dto.setParameters(paramDTOs);
        }

        return dto;
    }

    /**
     * Convert DTO to Entity
     */
    private ReportTemplate convertToEntity(ReportTemplateDTO dto) {
        ReportTemplate entity = new ReportTemplate();
        entity.setReportName(dto.getReportName());
        entity.setReportTitle(dto.getReportTitle());
        entity.setDescription(dto.getDescription());
        entity.setSqlQuery(dto.getSqlQuery());
        entity.setJavaPackageName(dto.getJavaPackageName());
        entity.setJrxmlPackageName(dto.getJrxmlPackageName());
        entity.setHtmlPackageName(dto.getHtmlPackageName());
        entity.setPageOrientation(dto.getPageOrientation());
        entity.setPageWidth(dto.getPageWidth());
        entity.setPageHeight(dto.getPageHeight());
        entity.setIsActive(dto.getIsActive());

        // Convert fields
        if (dto.getFields() != null) {
            List<ReportField> fields = new ArrayList<>();
            for (ReportFieldDTO fieldDTO : dto.getFields()) {
                ReportField field = convertFieldToEntity(fieldDTO);
                field.setReportTemplate(entity); // Set bidirectional relationship
                fields.add(field);
            }
            entity.setFields(fields);
        }

        // Convert parameters
        if (dto.getParameters() != null) {
            List<ReportParameter> parameters = new ArrayList<>();
            for (ReportParameterDTO paramDTO : dto.getParameters()) {
                ReportParameter param = convertParameterToEntity(paramDTO);
                param.setReportTemplate(entity); // Set bidirectional relationship
                parameters.add(param);
            }
            entity.setParameters(parameters);
        }

        return entity;
    }

    /**
     * Update entity from DTO
     */
    private void updateEntityFromDTO(ReportTemplate entity, ReportTemplateDTO dto) {
        entity.setReportTitle(dto.getReportTitle());
        entity.setDescription(dto.getDescription());
        entity.setSqlQuery(dto.getSqlQuery());
        entity.setJavaPackageName(dto.getJavaPackageName());
        entity.setJrxmlPackageName(dto.getJrxmlPackageName());
        entity.setHtmlPackageName(dto.getHtmlPackageName());
        entity.setPageOrientation(dto.getPageOrientation());
        entity.setPageWidth(dto.getPageWidth());
        entity.setPageHeight(dto.getPageHeight());
        entity.setIsActive(dto.getIsActive());

        // Update fields
        if (entity.getFields() != null) {
            entity.getFields().clear();
        } else {
            entity.setFields(new ArrayList<>());
        }

        if (dto.getFields() != null) {
            for (ReportFieldDTO fieldDTO : dto.getFields()) {
                ReportField field = convertFieldToEntity(fieldDTO);
                field.setReportTemplate(entity);
                entity.getFields().add(field);
            }
        }

        // Update parameters
        if (entity.getParameters() != null) {
            entity.getParameters().clear();
        } else {
            entity.setParameters(new ArrayList<>());
        }

        if (dto.getParameters() != null) {
            for (ReportParameterDTO paramDTO : dto.getParameters()) {
                ReportParameter param = convertParameterToEntity(paramDTO);
                param.setReportTemplate(entity);
                entity.getParameters().add(param);
            }
        }
    }

    // Field conversion methods
    private ReportFieldDTO convertFieldToDTO(ReportField entity) {
        ReportFieldDTO dto = new ReportFieldDTO();
        dto.setId(entity.getId());
        dto.setFieldName(entity.getFieldName());
        dto.setFieldLabel(entity.getFieldLabel());
        dto.setFieldType(entity.getFieldType());
        dto.setColumnWidth(entity.getColumnWidth());
        dto.setXPosition(entity.getXPosition());
        dto.setDisplayOrder(entity.getDisplayOrder());
        dto.setTextAlignment(entity.getTextAlignment());
        dto.setPattern(entity.getPattern());
        dto.setShowInReport(entity.getShowInReport());
        return dto;
    }

    private ReportField convertFieldToEntity(ReportFieldDTO dto) {
        ReportField entity = new ReportField();
        entity.setId(dto.getId());
        entity.setFieldName(dto.getFieldName());
        entity.setFieldLabel(dto.getFieldLabel());
        entity.setFieldType(dto.getFieldType());
        entity.setColumnWidth(dto.getColumnWidth() != null ? dto.getColumnWidth() : 120);
        entity.setXPosition(dto.getXPosition() != null ? dto.getXPosition() : 0);
        entity.setDisplayOrder(dto.getDisplayOrder() != null ? dto.getDisplayOrder() : 0);
        entity.setTextAlignment(dto.getTextAlignment() != null ? dto.getTextAlignment() : "Left");
        entity.setPattern(dto.getPattern());
        entity.setShowInReport(dto.getShowInReport() != null ? dto.getShowInReport() : true);
        return entity;
    }

    // Parameter conversion methods
    private ReportParameterDTO convertParameterToDTO(ReportParameter entity) {
        ReportParameterDTO dto = new ReportParameterDTO();
        dto.setId(entity.getId());
        dto.setParameterName(entity.getParameterName());
        dto.setParameterLabel(entity.getParameterLabel());
        dto.setParameterType(entity.getParameterType());
        dto.setIsRequired(entity.getIsRequired());
        dto.setDefaultValue(entity.getDefaultValue());
        dto.setDisplayOrder(entity.getDisplayOrder());
        return dto;
    }

    private ReportParameter convertParameterToEntity(ReportParameterDTO dto) {
        ReportParameter entity = new ReportParameter();
        entity.setId(dto.getId());
        entity.setParameterName(dto.getParameterName());
        entity.setParameterLabel(dto.getParameterLabel());
        entity.setParameterType(dto.getParameterType());
        entity.setIsRequired(dto.getIsRequired() != null ? dto.getIsRequired() : false);
        entity.setDefaultValue(dto.getDefaultValue());
        entity.setDisplayOrder(dto.getDisplayOrder() != null ? dto.getDisplayOrder() : 0);
        return entity;
    }
}