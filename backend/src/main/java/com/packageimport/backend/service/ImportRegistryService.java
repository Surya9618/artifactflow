package com.packageimport.backend.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.packageimport.backend.config.ApplicationProperties;
import com.packageimport.backend.model.ImportRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ImportRegistryService {

    private static final Logger log = LoggerFactory.getLogger(ImportRegistryService.class);

    private final ObjectMapper objectMapper;
    private final Path registryFile;

    public ImportRegistryService(ObjectMapper objectMapper, ApplicationProperties properties) {
        this.objectMapper = objectMapper;
        this.registryFile = Path.of(properties.getStorage().getRegistryFile()).toAbsolutePath().normalize();
    }

    public synchronized List<ImportRecord> listImports() {
        return new ArrayList<>(readAll());
    }

    public synchronized Optional<ImportRecord> findByEndpointKey(String endpointKey) {
        return readAll().stream().filter(record -> endpointKey.equals(record.getEndpointKey())).findFirst();
    }

    public synchronized ImportRecord save(ImportRecord record) {
        List<ImportRecord> records = readAll();
        records.removeIf(existing -> record.getEndpointKey().equals(existing.getEndpointKey()));
        records.add(0, record);
        writeAll(records);
        log.info("Saved import record for userId={} username=\"{}\" package={} version={} at registryFile={}",
                record.getImportedByUserId(), record.getImportedByUsername(),
                record.getPackageName(), record.getVersion(), registryFile);
        return record;
    }

    private List<ImportRecord> readAll() {
        ensureRegistryFile();
        try {
            return objectMapper.readValue(registryFile.toFile(), new TypeReference<List<ImportRecord>>() { });
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read import registry.", e);
        }
    }

    private void writeAll(List<ImportRecord> records) {
        ensureRegistryFile();
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(registryFile.toFile(), records);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write import registry.", e);
        }
    }

    private void ensureRegistryFile() {
        try {
            Files.createDirectories(registryFile.getParent());
            if (!Files.exists(registryFile)) {
                Files.writeString(registryFile, "[]");
                log.info("Created import registry file at {}", registryFile);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to initialize import registry.", e);
        }
    }
}
