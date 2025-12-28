package com.asg.hb.reportEngine.template;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "report_parameters")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportParameter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_template_id", nullable = false)
    private ReportTemplate reportTemplate;

    @Column(nullable = false)
    private String parameterName;

    @Column(nullable = false)
    private String parameterLabel;

    @Column(nullable = false)
    private String parameterType; // String, Integer, Date, Boolean

    @Column(nullable = false)
    private Boolean isRequired = false;

    private String defaultValue;

    @Column(nullable = false)
    private Integer displayOrder;
}