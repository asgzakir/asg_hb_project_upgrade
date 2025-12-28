package ${packageName}.repository;

import ${packageName}.model.${entityName};
import org.springframework.data.jpa.repository.JpaRepository;
<#if hasCode>
import org.springframework.data.jpa.repository.Query;
import java.util.List;
</#if>
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ${entityName}Repository extends JpaRepository<${entityName}, Long> {
<#if hasCode>
    Optional<${entityName}> findByCode(String code);

    @Query("SELECT e.code FROM ${entityName} e WHERE e.code IS NOT NULL")
    List<String> findAllCodes();
</#if>
<#list fields as field>
<#if field.unique>
    Optional<${entityName}> findBy${field.fieldName?cap_first}(${field.fieldType} ${field.fieldName});
</#if>
</#list>
}