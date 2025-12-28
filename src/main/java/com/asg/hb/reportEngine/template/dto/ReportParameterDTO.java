package com.asg.hb.reportEngine.template.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportParameterDTO {
    private Long id;
    private String parameterName;
    private String parameterLabel;
    private String parameterType;

    @JsonProperty(defaultValue = "false")
    private Boolean isRequired = false;

    private String defaultValue;

    @JsonProperty(defaultValue = "0")
    private Integer displayOrder = 0;
}