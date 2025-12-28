package com.asg.hb.reportEngine.template;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "report_fields")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportField {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_template_id", nullable = false)
    private ReportTemplate reportTemplate;

    @Column(nullable = false)
    private String fieldName;

    @Column(nullable = false)
    private String fieldLabel;

    @Column(nullable = false)
    private String fieldType; // String, Integer, BigDecimal, Date, Boolean

    @Column(nullable = false)
    private Integer columnWidth;

    @Column(nullable = false)
    private Integer xPosition;

    @Column(nullable = false)
    private Integer displayOrder;

    @Column(nullable = false)
    private String textAlignment = "Left"; // Left, Center, Right

    private String pattern; // For formatting numbers and dates

    @Column(nullable = false)
    private Boolean showInReport = true;
}