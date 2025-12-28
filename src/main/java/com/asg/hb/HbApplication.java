package com.asg.hb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.autoconfigure.freemarker.FreeMarkerAutoConfiguration;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;


@SpringBootApplication(exclude = {FreeMarkerAutoConfiguration.class})
@EnableCaching
@EntityScan(basePackages = {
        "com.asg.hb.admin.model",
        "com.asg.hb.accounts.model",
        "com.asg.hb.sales.model",
        "com.asg.hb.accounts_new.model",
        "com.asg.hb.generator.model",
        "com.asg.hb.*"
})
@EnableJpaRepositories(basePackages = {
        "com.asg.hb.admin.repository",
        "com.asg.hb.accounts.repository",
        "com.asg.hb.sales.repository",
        "com.asg.hb.accounts_new.repository",
        "com.asg.hb.*"
})
public class HbApplication {

    public static void main(String[] args) {
        SpringApplication.run(HbApplication.class, args);
    }

}
