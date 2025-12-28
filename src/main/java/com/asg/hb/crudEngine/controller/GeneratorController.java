package com.asg.hb.crudEngine.controller;

import com.asg.hb.crudEngine.model.EntityMetadata;
import com.asg.hb.crudEngine.service.CrudGeneratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/generator")
@RequiredArgsConstructor
@Slf4j
public class GeneratorController {

    private final CrudGeneratorService generatorService;

    /**
     * Show the entity designer form
     */
    @GetMapping
    public String showGeneratorPage(Model model) {
        model.addAttribute("entityMetadata", new EntityMetadata());
        return "crudEngine/entityDesigner";
    }

    /**
     * Generate CRUD from submitted form data
     */
    @PostMapping("/generate")
    @ResponseBody
    public CrudGeneratorService.GenerationResult generateCrud(@RequestBody EntityMetadata metadata) {
        log.info("Generating CRUD for entity: {}", metadata.getEntityName());

        // Validate metadata
        if (metadata.getEntityName() == null || metadata.getEntityName().isEmpty()) {
            CrudGeneratorService.GenerationResult result = new CrudGeneratorService.GenerationResult();
            result.setSuccess(false);
            result.setMessage("Entity name is required");
            return result;
        }

        // Set defaults if not provided
        if (metadata.getPackageName() == null || metadata.getPackageName().isEmpty()) {
            metadata.setPackageName("com.asg.hb." + metadata.getModuleName());
        }

        if (metadata.getTableName() == null || metadata.getTableName().isEmpty()) {
            metadata.setTableName(toSnakeCase(metadata.getEntityName()));
        }

        if (metadata.getMenuUrl() == null || metadata.getMenuUrl().isEmpty()) {
            metadata.setMenuUrl("/" + metadata.getModuleName() + "/" +
                    toSnakeCase(metadata.getEntityName()));
        }

        // Initialize collections if null to prevent null pointer exceptions
        if (metadata.getFields() == null) {
            metadata.setFields(new java.util.ArrayList<>());
        }

        if (metadata.getRelationships() == null) {
            metadata.setRelationships(new java.util.ArrayList<>());
        }

        // Generate CRUD
        return generatorService.generateCompleteCrud(metadata);
    }

    /**
     * Get entity metadata as JSON (for testing/preview)
     */
    @GetMapping("/preview")
    @ResponseBody
    public EntityMetadata previewMetadata(@RequestParam String entityName,
                                          @RequestParam String moduleName) {
        EntityMetadata metadata = new EntityMetadata();
        metadata.setEntityName(entityName);
        metadata.setModuleName(moduleName);
        metadata.setTableName(toSnakeCase(entityName));
        metadata.setPackageName("com.asg.hb." + moduleName);
        metadata.setMenuUrl("/" + moduleName + "/" + toSnakeCase(entityName));
        metadata.setMenuDisplayName(entityName + " Management");

        return metadata;
    }

    /**
     * Convert camelCase to snake_case
     */
    private String toSnakeCase(String str) {
        return str.replaceAll("([a-z])([A-Z]+)", "$1_$2").toLowerCase();
    }
}