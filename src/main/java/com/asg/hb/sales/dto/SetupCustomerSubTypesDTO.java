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
public class SetupCustomerSubTypesDTO {

    private Long id;

    @NotBlank(message = "Customer sub-type code is required")
    private String code;

    @NotBlank(message = "Customer sub-type name is required")
    private String name;

    @NotNull(message = "Customer type is required")
    private Long customerTypeId;      // ID only for transport
    private String customerTypeName;  // read-only display
    private String nameBangla;

    private Boolean status;
}