package com.asg.hb.crudEngine.service;

import com.asg.hb.crudEngine.model.EntityMetadata;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class CrudGeneratorService {

    private final Configuration freemarkerConfig;

    public CrudGeneratorService(@Qualifier("crudGeneratorFreemarkerConfig") Configuration freemarkerConfig) {
        this.freemarkerConfig = freemarkerConfig;
    }

    // Base directory for generated files (adjust as needed)
    private static final String BASE_PATH = "src/main/java/";
    private static final String RESOURCES_PATH = "src/main/resources/templates/";

    /**
     * Generate complete CRUD for an entity
     */
    public GenerationResult generateCompleteCrud(EntityMetadata metadata) {
        GenerationResult result = new GenerationResult();

        try {
            // Prepare data model for templates
            Map<String, Object> dataModel = prepareDataModel(metadata);

            // Generate each layer
            result.setEntityPath(generateEntity(metadata, dataModel));
            result.setDtoPath(generateDTO(metadata, dataModel));
            result.setRepositoryPath(generateRepository(metadata, dataModel));
            result.setServicePath(generateService(metadata, dataModel));
            result.setServiceImplPath(generateServiceImpl(metadata, dataModel));
            result.setControllerPath(generateController(metadata, dataModel));
            result.setViewPath(generateView(metadata, dataModel));

            result.setSuccess(true);
            result.setMessage("CRUD generated successfully for " + metadata.getEntityName());

            log.info("Successfully generated CRUD for: {}", metadata.getEntityName());

        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("Error generating CRUD: " + e.getMessage());
            log.error("Error generating CRUD for {}: ", metadata.getEntityName(), e);
        }

        return result;
    }

    /**
     * Prepare data model for FreeMarker templates
     */
    private Map<String, Object> prepareDataModel(EntityMetadata metadata) {
        Map<String, Object> model = new HashMap<>();

        model.put("entityName", metadata.getEntityName());
        model.put("entityNameLower", metadata.getEntityName().toLowerCase());
        model.put("entityNameCamel", toCamelCase(metadata.getEntityName()));
        model.put("tableName", metadata.getTableName());
        model.put("packageName", metadata.getPackageName());
        model.put("moduleName", metadata.getModuleName());
        model.put("menuUrl", metadata.getMenuUrl());
        model.put("menuDisplayName", metadata.getMenuDisplayName());
        model.put("hasNameBangla", metadata.isHasNameBangla());
        model.put("hasCode", metadata.isHasCode());
        model.put("hasStatus", metadata.isHasStatus());
        model.put("hasPagination", metadata.isHasPagination());
        model.put("fields", metadata.getFields());
        model.put("relationships", metadata.getRelationships());

        return model;
    }

    /**
     * Generate Entity class
     */
    private String generateEntity(EntityMetadata metadata, Map<String, Object> dataModel)
            throws IOException, TemplateException {

        Template template = freemarkerConfig.getTemplate("entity.ftl");
        String outputPath = getOutputPath(metadata, "model", metadata.getEntityName() + ".java");

        return generateFile(template, dataModel, outputPath);
    }

    /**
     * Generate DTO class
     */
    private String generateDTO(EntityMetadata metadata, Map<String, Object> dataModel)
            throws IOException, TemplateException {

        Template template = freemarkerConfig.getTemplate("dto.ftl");
        String outputPath = getOutputPath(metadata, "dto", metadata.getEntityName() + "DTO.java");

        return generateFile(template, dataModel, outputPath);
    }

    /**
     * Generate Repository interface
     */
    private String generateRepository(EntityMetadata metadata, Map<String, Object> dataModel)
            throws IOException, TemplateException {

        Template template = freemarkerConfig.getTemplate("repository.ftl");
        String outputPath = getOutputPath(metadata, "repository",
                metadata.getEntityName() + "Repository.java");

        return generateFile(template, dataModel, outputPath);
    }

    /**
     * Generate Service interface
     */
    private String generateService(EntityMetadata metadata, Map<String, Object> dataModel)
            throws IOException, TemplateException {

        Template template = freemarkerConfig.getTemplate("service.ftl");
        String outputPath = getOutputPath(metadata, "service",
                metadata.getEntityName() + "Service.java");

        return generateFile(template, dataModel, outputPath);
    }

    /**
     * Generate Service implementation
     */
    private String generateServiceImpl(EntityMetadata metadata, Map<String, Object> dataModel)
            throws IOException, TemplateException {

        Template template = freemarkerConfig.getTemplate("service-impl.ftl");
        String outputPath = getOutputPath(metadata, "service",
                metadata.getEntityName() + "ServiceImpl.java");

        return generateFile(template, dataModel, outputPath);
    }

    /**
     * Generate Controller
     */
    private String generateController(EntityMetadata metadata, Map<String, Object> dataModel)
            throws IOException, TemplateException {

        Template template = freemarkerConfig.getTemplate("controller.ftl");
        String outputPath = getOutputPath(metadata, "controller",
                metadata.getEntityName() + "Controller.java");

        return generateFile(template, dataModel, outputPath);
    }

    /**
     * Generate Thymeleaf view
     */
    private String generateView(EntityMetadata metadata, Map<String, Object> dataModel)
            throws IOException, TemplateException {

        Template template = freemarkerConfig.getTemplate("view.ftl");
        String viewPath = metadata.getModuleName() + "/" +
                metadata.getEntityName().toLowerCase() + "Page.html";
        String outputPath = RESOURCES_PATH + viewPath;

        return generateFile(template, dataModel, outputPath);
    }

    /**
     * Generate file from template
     */
    private String generateFile(Template template, Map<String, Object> dataModel, String outputPath)
            throws IOException, TemplateException {

        // Create parent directories if they don't exist
        Path path = Paths.get(outputPath);
        Files.createDirectories(path.getParent());

        // Generate file
        try (Writer fileWriter = new FileWriter(outputPath)) {
            template.process(dataModel, fileWriter);
        }

        log.info("Generated file: {}", outputPath);
        return outputPath;
    }

    /**
     * Get output path for generated file
     */
    private String getOutputPath(EntityMetadata metadata, String layer, String fileName) {
        String packagePath = metadata.getPackageName().replace(".", "/");
        return BASE_PATH + packagePath + "/" + layer + "/" + fileName;
    }

    /**
     * Convert to camelCase
     */
    private String toCamelCase(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return Character.toLowerCase(str.charAt(0)) + str.substring(1);
    }

    /**
     * Generation result class
     */
    @lombok.Data
    public static class GenerationResult {
        private boolean success;
        private String message;
        private String entityPath;
        private String dtoPath;
        private String repositoryPath;
        private String servicePath;
        private String serviceImplPath;
        private String controllerPath;
        private String viewPath;
    }
}