package com.asg.hb.accounts.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountSubsidiaryDTO {

    private Long id;

    @Size(max = 20, message = "Code cannot exceed 20 characters")
    private String code;

    @NotBlank(message = "Subsidiary name is required")
    @Size(max = 255, message = "Name cannot exceed 255 characters")
    private String name;

    @NotBlank(message = "Subsidiary Bangla name is required")
    @Size(max = 255, message = "Bangla name cannot exceed 255 characters")
    private String nameBangla;

    private Boolean status;
}