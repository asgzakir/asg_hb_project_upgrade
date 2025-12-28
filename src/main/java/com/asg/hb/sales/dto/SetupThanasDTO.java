package com.asg.hb.sales.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SetupThanasDTO {

    private Long id;

    @NotBlank(message = "Thana code is required")
    @Size(max = 50, message = "Code cannot exceed 50 characters")
    private String code;

    @NotNull(message = "Division is required")
    private Long divisionId;

    private String divisionName;

    @NotNull(message = "District is required")
    private Long districtId;

    private String districtName;

    @NotNull(message = "Upazila is required")
    private Long upazilaId;

    private String upazilaName;

    @NotBlank(message = "Thana name is required")
    @Size(max = 100, message = "Name cannot exceed 100 characters")
    private String name;

    @Size(max = 100, message = "Bangla name cannot exceed 100 characters")
    private String nameBangla;

    private Boolean status;
}