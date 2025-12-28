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
@Table(name = "account_subsidiary", indexes = {
        @Index(name = "idx_subsidiary_code", columnList = "code"),
        @Index(name = "idx_subsidiary_status", columnList = "status")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class AccountSubsidiary extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Subsidiary code is required")
    @Size(max = 20, message = "Code cannot exceed 20 characters")
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @NotBlank(message = "Subsidiary name is required")
    @Size(max = 255, message = "Name cannot exceed 255 characters")
    @Column(length = 255)
    private String name;

    @NotBlank(message = "Subsidiary Bangla name is required")
    @Size(max = 255, message = "Bangla name cannot exceed 255 characters")
    @Column(length = 255)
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