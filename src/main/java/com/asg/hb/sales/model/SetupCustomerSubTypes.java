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
@Table(name = "setup_customer_sub_types", indexes = {
        @Index(name = "idx_customer_sub_type_code", columnList = "code"),
        @Index(name = "idx_customer_sub_type_status", columnList = "status"),
        @Index(name = "idx_customer_sub_type_customer_type", columnList = "customer_type_id")
})
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class SetupCustomerSubTypes extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Customer sub-type code is required")
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @NotBlank(message = "Customer sub-type name is required")
    @Column(nullable = false, length = 100)
    private String name;

    @NotNull(message = "Customer type is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_type_id", nullable = false)
    private SetupCustomerTypes setupCustomerTypes;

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