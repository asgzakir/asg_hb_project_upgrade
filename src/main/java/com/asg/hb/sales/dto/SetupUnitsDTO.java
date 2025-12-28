package com.asg.hb.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SetupUnitsDTO {

    private Long id;

    @NotBlank(message = "Unit code is required")
    @Size(max = 20, message = "Code cannot exceed 20 characters")
    private String code;

    @NotBlank(message = "Unit name is required")
    @Size(max = 255, message = "Name cannot exceed 255 characters")
    private String name;

    @NotBlank(message = "Bangla name is required")
    @Size(max = 255, message = "Bangla name cannot exceed 255 characters")
    private String nameBangla;

    @Size(max = 255, message = "Remarks cannot exceed 255 characters")
    private String remarks;

    private Boolean status;
}