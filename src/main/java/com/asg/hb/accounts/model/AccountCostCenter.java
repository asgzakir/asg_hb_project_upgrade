package com.asg.hb.accounts.model;

import com.asg.hb.common.util.AuditableEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "account_cost_center", indexes = {
        @Index(name = "idx_cost_center_code", columnList = "code"),
        @Index(name = "idx_cost_center_status", columnList = "status")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class AccountCostCenter extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Cost center code is required")
    @Size(max = 20, message = "Code cannot exceed 20 characters")
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @NotBlank(message = "Cost center name is required")
    @Size(max = 255, message = "Name cannot exceed 255 characters")
    @Column(nullable = false, length = 255)
    private String name;

    @NotBlank(message = "Cost center Bangla name is required")
    @Size(max = 255, message = "Bangla name cannot exceed 255 characters")
    @Column(nullable = false, length = 255)
    private String nameBangla;

    @Size(max = 255, message = "Remarks cannot exceed 255 characters")
    @Column(length = 255)
    private String remarks;

    @Column(nullable = false)
    private Boolean status = true;

    @PrePersist
    protected void onCreate() {
        if (status == null) {
            status = true;
        }
    }
}