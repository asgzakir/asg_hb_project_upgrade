package ${packageName}.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
<#list fields as field>
<#if field.fieldType == "BigDecimal">
import java.math.BigDecimal;
</#if>
<#if field.fieldType == "LocalDate" || field.fieldType == "LocalDateTime">
import java.time.${field.fieldType};
</#if>
</#list>

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ${entityName}DTO {
    private Long id;
<#if hasCode>
    private String code;
</#if>
<#list fields as field>
    private ${field.fieldType} ${field.fieldName};
</#list>
<#if hasNameBangla>
    private String nameBangla;
</#if>
<#if hasStatus>
    private Boolean status;
</#if>
<#list relationships as rel>
    private Long ${rel.fieldName}Id;
    private String ${rel.fieldName}Name;
</#list>
}