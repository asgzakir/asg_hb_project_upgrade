package com.asg.hb.crudEngine.config;

import freemarker.template.Configuration;
import freemarker.template.TemplateExceptionHandler;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class TemplateEngineConfig {

    @Bean(name = "crudGeneratorFreemarkerConfig")
    @ConditionalOnProperty(name = "crud.generator.enabled", havingValue = "true", matchIfMissing = true)
    public Configuration crudGeneratorFreemarkerConfig() throws IOException {
        Configuration cfg = new Configuration(Configuration.VERSION_2_3_32);

        // Set template directory (resources/templates/generator)
        cfg.setClassForTemplateLoading(this.getClass(), "/templates/crudEngine");

        // Set default encoding
        cfg.setDefaultEncoding("UTF-8");

        // Error handling
        cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);

        // Don't log exceptions
        cfg.setLogTemplateExceptions(false);

        // Wrap unchecked exceptions
        cfg.setWrapUncheckedExceptions(true);

        return cfg;
    }
}