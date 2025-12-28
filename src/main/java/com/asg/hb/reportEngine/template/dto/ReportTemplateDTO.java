package com.asg.hb.reportEngine.template.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportTemplateDTO {
    private Long id;
    private String reportName;
    private String reportTitle;
    private String description;
    private String sqlQuery;
    private String javaPackageName;
    private String jrxmlPackageName;
    private String htmlPackageName;
    private String pageOrientation;
    private Integer pageWidth;
    private Integer pageHeight;
    private List<ReportFieldDTO> fields;
    private List<ReportParameterDTO> parameters;
    private Boolean isActive;
}