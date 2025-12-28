package com.asg.hb.reportEngine.template.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportFieldDTO {
    private Long id;
    private String fieldName;
    private String fieldLabel;
    private String fieldType;

    @JsonProperty(defaultValue = "120")
    private Integer columnWidth = 120;

    @JsonProperty(defaultValue = "0")
    private Integer xPosition = 0;

    @JsonProperty(defaultValue = "0")
    private Integer displayOrder = 0;

    @JsonProperty(defaultValue = "Left")
    private String textAlignment = "Left";

    private String pattern;

    @JsonProperty(defaultValue = "true")
    private Boolean showInReport = true;
}