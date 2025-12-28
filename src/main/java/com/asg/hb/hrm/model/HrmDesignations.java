package com.asg.hb.hrm.model;

import com.asg.hb.common.util.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "hrm_designations", indexes = {
        @Index(name = "idx_designation_code", columnList = "code"),
        @Index(name = "idx_designation_status", columnList = "status")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class HrmDesignations extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Designation code is required")
    @Size(max = 20, message = "Code cannot exceed 20 characters")
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @NotBlank(message = "Designation name is required")
    @Size(max = 255, message = "Name cannot exceed 255 characters")
    @Column(nullable = false, length = 255)
    private String name;

    @Size(max = 255, message = "Remarks cannot exceed 255 characters")
    @Column(length = 255)
    private String remarks;

    @Size(max = 100, message = "Bangla name cannot exceed 100 characters")
    @Column(name = "name_bangla", length = 100)
    private String nameBangla;

    @Column(nullable = false)
    private Boolean status = true;

    @PrePersist
    protected void onCreate() {
        if (status == null) {
            status = true;
        }
    }
}