package com.packageimport.backend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class ApplicationPathInitializer {

    private static final Logger log = LoggerFactory.getLogger(ApplicationPathInitializer.class);

    @Bean
    ApplicationRunner initializeApplicationPaths(ApplicationProperties properties) {
        return args -> {
            createParentDirectory(Path.of(properties.getStorage().getRegistryFile()));
            createDirectory(Path.of(properties.getStorage().getNfsRoot()));
            createDirectory(Path.of(properties.getStorage().getTempDir()));
            createParentDirectory(Path.of(properties.getLogging().getAppFile()));
            createParentDirectory(Path.of(properties.getLogging().getImportAuditFile()));
        };
    }

    private void createDirectory(Path path) throws Exception {
        Files.createDirectories(path.toAbsolutePath().normalize());
        log.info("Ensured application directory exists at {}", path.toAbsolutePath().normalize());
    }

    private void createParentDirectory(Path filePath) throws Exception {
        Path parent = filePath.toAbsolutePath().normalize().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
            log.info("Ensured application directory exists at {}", parent);
        }
    }
}
