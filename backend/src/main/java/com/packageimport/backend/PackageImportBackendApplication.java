package com.packageimport.backend;

import com.packageimport.backend.config.ApplicationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(ApplicationProperties.class)
public class PackageImportBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(PackageImportBackendApplication.class, args);
    }
}
