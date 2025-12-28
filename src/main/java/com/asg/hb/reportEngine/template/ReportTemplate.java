package com.asg.hb.reportEngine.template;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "report_templates")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String reportName;

    @Column(nullable = false)
    private String reportTitle;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String sqlQuery;

    @Column(nullable = false)
    private String javaPackageName;

    @Column(nullable = false)
    private String jrxmlPackageName;

    @Column(nullable = false)
    private String htmlPackageName;

    @Column(nullable = false)
    private String pageOrientation = "Portrait"; // Portrait or Landscape

    @Column(nullable = false)
    private Integer pageWidth = 595; // A4 Portrait width

    @Column(nullable = false)
    private Integer pageHeight = 842; // A4 Portrait height

    @OneToMany(mappedBy = "reportTemplate", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReportField> fields;

    @OneToMany(mappedBy = "reportTemplate", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ReportParameter> parameters;

    @Column(nullable = false)
    private Boolean isActive = true;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    private String createdBy;
    private String updatedBy;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}