package ${packageName}.model;

import com.asg.hb.common.util.AuditableEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
<#if relationships?has_content>
<#list relationships as rel>
import ${rel.targetPackage}.${rel.targetEntity};
</#list>
</#if>
<#list fields as field>
<#if field.fieldType == "BigDecimal">
import java.math.BigDecimal;
</#if>
<#if field.fieldType == "LocalDate" || field.fieldType == "LocalDateTime">
import java.time.${field.fieldType};
</#if>
</#list>

@Entity
@Table(name = "${tableName}")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class ${entityName} extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

<#if hasCode>
    @Column(nullable = false, unique = true, length = 20)
    private String code;

</#if>
<#list fields as field>
    <#if field.unique>
    @Column(<#if !field.nullable>nullable = false, </#if>unique = true<#if field.length??>, length = ${field.length}</#if>)
    <#else>
    @Column(<#if !field.nullable>nullable = false<#if field.length??>, </#if></#if><#if field.length??>length = ${field.length}</#if>)
    </#if>
    private ${field.fieldType} ${field.fieldName};

</#list>
<#if hasNameBangla>
    @Column(name = "name_bangla", length = 100)
    private String nameBangla;

</#if>
<#if hasStatus>
    @Column(nullable = false)
    private Boolean status = true;

</#if>
<#list relationships as rel>
    @${rel.relationshipType}(fetch = FetchType.LAZY)
    <#if rel.relationshipType == "ManyToOne">
    @JoinColumn(name = "${rel.joinColumn}"<#if !rel.nullable>, nullable = false</#if>)
    </#if>
    private ${rel.targetEntity} ${rel.fieldName};

</#list>
}