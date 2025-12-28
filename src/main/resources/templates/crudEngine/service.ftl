package ${packageName}.service;

import ${packageName}.dto.${entityName}DTO;
import ${packageName}.model.${entityName};
<#if hasPagination>
import org.springframework.data.domain.Page;
</#if>

import java.util.List;

public interface ${entityName}Service {
    List<${entityName}> getAll${entityName}();
    ${entityName} get${entityName}ById(Long id);
    ${entityName} save${entityName}(${entityName} ${entityNameCamel});
    void delete${entityName}(Long id);

    // DTO methods
    List<${entityName}DTO> getAll${entityName}DTO();
    ${entityName}DTO get${entityName}DTOById(Long id);
    ${entityName}DTO create${entityName}(${entityName}DTO ${entityNameCamel}DTO);
    ${entityName}DTO update${entityName}(Long id, ${entityName}DTO ${entityNameCamel}DTO);
<#if hasPagination>

    // Pagination method
    Page<${entityName}DTO> getAll${entityName}DTOPaginated(int page, int size);
</#if>
}
