package com.asg.hb.sales.model;

import com.asg.hb.common.util.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "setup_thanas", indexes = {
        @Index(name = "idx_thana_code", columnList = "code"),
        @Index(name = "idx_thana_status", columnList = "status"),
        @Index(name = "idx_thana_division", columnList = "division_id"),
        @Index(name = "idx_thana_district", columnList = "district_id"),
        @Index(name = "idx_thana_upazila", columnList = "upazila_id")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class SetupThanas extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Thana code is required")
    @Size(max = 50, message = "Code cannot exceed 50 characters")
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @NotNull(message = "Division is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "division_id", nullable = false)
    private SetupDivisions division;

    @NotNull(message = "District is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "district_id", nullable = false)
    private SetupDistricts district;

    @NotNull(message = "Upazila is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "upazila_id", nullable = false)
    private SetupUpazilas upazila;

    @NotBlank(message = "Thana name is required")
    @Size(max = 100, message = "Name cannot exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String name;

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