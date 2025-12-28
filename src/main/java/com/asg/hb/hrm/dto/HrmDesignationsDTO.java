package com.asg.hb.hrm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HrmDesignationsDTO {

    private Long id;

    @Size(max = 20, message = "Code cannot exceed 20 characters")
    private String code;

    @NotBlank(message = "Designation name is required")
    @Size(max = 255, message = "Name cannot exceed 255 characters")
    private String name;

    @Size(max = 255, message = "Remarks cannot exceed 255 characters")
    private String remarks;

    @Size(max = 100, message = "Bangla name cannot exceed 100 characters")
    private String nameBangla;

    private Boolean status;
}