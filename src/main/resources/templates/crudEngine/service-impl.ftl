package ${packageName}.service;

import ${packageName}.dto.${entityName}DTO;
import ${packageName}.model.${entityName};
import ${packageName}.repository.${entityName}Repository;
<#list relationships as rel>
import ${rel.targetPackage}.${rel.targetEntity};
import ${rel.targetPackage?replace(".model", ".repository")}.${rel.targetEntity}Repository;
</#list>
import lombok.RequiredArgsConstructor;
<#if hasPagination>
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
</#if>
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ${entityName}ServiceImpl implements ${entityName}Service {

    private final ${entityName}Repository ${entityNameCamel}Repository;
<#list relationships as rel>
    private final ${rel.targetEntity}Repository ${rel.fieldName}Repository;
</#list>

    @Override
    public List<${entityName}> getAll${entityName}() {
        return ${entityNameCamel}Repository.findAll();
    }

    @Override
    public ${entityName} get${entityName}ById(Long id) {
        return ${entityNameCamel}Repository.findById(id).orElse(null);
    }

    @Override
    public ${entityName} save${entityName}(${entityName} ${entityNameCamel}) {
        return ${entityNameCamel}Repository.save(${entityNameCamel});
    }

    @Override
    public void delete${entityName}(Long id) {
        ${entityNameCamel}Repository.deleteById(id);
    }

    @Override
    public List<${entityName}DTO> getAll${entityName}DTO() {
        return ${entityNameCamel}Repository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
<#if hasPagination>

    @Override
    public Page<${entityName}DTO> getAll${entityName}DTOPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<${entityName}> ${entityNameCamel}Page = ${entityNameCamel}Repository.findAll(pageable);
        return ${entityNameCamel}Page.map(this::convertToDTO);
    }
</#if>

    @Override
    public ${entityName}DTO get${entityName}DTOById(Long id) {
        ${entityName} ${entityNameCamel} = ${entityNameCamel}Repository.findById(id)
                .orElseThrow(() -> new RuntimeException("${entityName} not found with id: " + id));
        return convertToDTO(${entityNameCamel});
    }

    @Override
    @Transactional
    public ${entityName}DTO create${entityName}(${entityName}DTO ${entityNameCamel}DTO) {
        ${entityName} ${entityNameCamel} = convertToEntity(${entityNameCamel}DTO);
<#if hasCode>
        // Generate unique code if not provided
        if (${entityNameCamel}.getCode() == null || ${entityNameCamel}.getCode().isEmpty()) {
            ${entityNameCamel}.setCode(generateNextCode());
        }
</#if>
        ${entityName} saved${entityName} = ${entityNameCamel}Repository.save(${entityNameCamel});
        return convertToDTO(saved${entityName});
    }

    @Override
    @Transactional
    public ${entityName}DTO update${entityName}(Long id, ${entityName}DTO ${entityNameCamel}DTO) {
        ${entityName} existing${entityName} = ${entityNameCamel}Repository.findById(id)
                .orElseThrow(() -> new RuntimeException("${entityName} not found with id: " + id));

<#list relationships as rel>
        ${rel.targetEntity} ${rel.fieldName} = ${rel.fieldName}Repository.findById(${entityNameCamel}DTO.get${rel.fieldName?cap_first}Id())
                .orElseThrow(() -> new RuntimeException("${rel.targetEntity} not found with id: " + ${entityNameCamel}DTO.get${rel.fieldName?cap_first}Id()));

</#list>
<#if hasCode>
        // Code should not be updated, so we keep the existing code
        // existing${entityName}.setCode(${entityNameCamel}DTO.getCode());
</#if>
<#list fields as field>
        existing${entityName}.set${field.fieldName?cap_first}(${entityNameCamel}DTO.get${field.fieldName?cap_first}());
</#list>
<#if hasNameBangla>
        existing${entityName}.setNameBangla(${entityNameCamel}DTO.getNameBangla());
</#if>
<#if hasStatus>
        existing${entityName}.setStatus(${entityNameCamel}DTO.getStatus());
</#if>
<#list relationships as rel>
        existing${entityName}.set${rel.fieldName?cap_first}(${rel.fieldName});
</#list>

        ${entityName} updated${entityName} = ${entityNameCamel}Repository.save(existing${entityName});
        return convertToDTO(updated${entityName});
    }
<#if hasCode>

    /**
     * Generate next unique code
     */
    private String generateNextCode() {
        Long maxCode = findMaxNumericCode();
        long nextCode = (maxCode==0) ? 1000000L : maxCode + 1;
        return String.valueOf(nextCode);
    }

    public Long findMaxNumericCode() {
            List<String> codes = ${entityNameCamel}Repository.findAllCodes();

            return codes.stream()
                    .filter(code -> code.matches("^[0-9]+$"))
                    .map(Long::parseLong)
                    .max(Long::compareTo)
                    .orElse(0L);
    }
</#if>

    // Utility methods for conversion
    private ${entityName}DTO convertToDTO(${entityName} ${entityNameCamel}) {
        if (${entityNameCamel} == null) {
            return null;
        }
        ${entityName}DTO dto = new ${entityName}DTO();
        dto.setId(${entityNameCamel}.getId());
<#if hasCode>
        dto.setCode(${entityNameCamel}.getCode());
</#if>
<#list fields as field>
        dto.set${field.fieldName?cap_first}(${entityNameCamel}.get${field.fieldName?cap_first}());
</#list>
<#if hasNameBangla>
        dto.setNameBangla(${entityNameCamel}.getNameBangla());
</#if>
<#if hasStatus>
        dto.setStatus(${entityNameCamel}.getStatus());
</#if>
<#list relationships as rel>
        dto.set${rel.fieldName?cap_first}Id(${entityNameCamel}.get${rel.fieldName?cap_first}().getId());
        dto.set${rel.fieldName?cap_first}Name(${entityNameCamel}.get${rel.fieldName?cap_first}().getName());
</#list>
        return dto;
    }

    private ${entityName} convertToEntity(${entityName}DTO ${entityNameCamel}DTO) {
        if (${entityNameCamel}DTO == null) {
            return null;
        }

<#list relationships as rel>
        ${rel.targetEntity} ${rel.fieldName} = ${rel.fieldName}Repository.findById(${entityNameCamel}DTO.get${rel.fieldName?cap_first}Id())
                .orElseThrow(() -> new RuntimeException("${rel.targetEntity} not found with id: " + ${entityNameCamel}DTO.get${rel.fieldName?cap_first}Id()));

</#list>
        ${entityName} ${entityNameCamel} = new ${entityName}();
        ${entityNameCamel}.setId(${entityNameCamel}DTO.getId());
<#if hasCode>
        ${entityNameCamel}.setCode(${entityNameCamel}DTO.getCode());
</#if>
<#list fields as field>
        ${entityNameCamel}.set${field.fieldName?cap_first}(${entityNameCamel}DTO.get${field.fieldName?cap_first}());
</#list>
<#if hasNameBangla>
        ${entityNameCamel}.setNameBangla(${entityNameCamel}DTO.getNameBangla());
</#if>
<#if hasStatus>
        ${entityNameCamel}.setStatus(${entityNameCamel}DTO.getStatus() != null ? ${entityNameCamel}DTO.getStatus() : true);
</#if>
<#list relationships as rel>
        ${entityNameCamel}.set${rel.fieldName?cap_first}(${rel.fieldName});
</#list>
        return ${entityNameCamel};
    }
}