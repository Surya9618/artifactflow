package com.packageimport.backend.controller;

import com.packageimport.backend.dto.ImportRequest;
import com.packageimport.backend.dto.ImportResponse;
import com.packageimport.backend.model.ImportRecord;
import com.packageimport.backend.config.ApplicationProperties;
import com.packageimport.backend.service.PackageImportService;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ImportController {

    private final PackageImportService packageImportService;
    private final ApplicationProperties properties;

    public ImportController(PackageImportService packageImportService, ApplicationProperties properties) {
        this.packageImportService = packageImportService;
        this.properties = properties;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("status", "ok");
        payload.put("service", "package-import-backend");
        payload.put("time", Instant.now().toString());
        return payload;
    }

    @GetMapping("/imports")
    public Map<String, List<ImportRecord>> listImports() {
        return Map.of("imports", packageImportService.listImports());
    }

    @PostMapping("/imports/private-key")
    public Map<String, Object> uploadPrivateKey(@RequestParam("privateKey") MultipartFile privateKey) {
        if (privateKey.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Private key file is required.");
        }

        try {
            Path uploadDir = Path.of(properties.getStorage().getTempDir(), "private-keys")
                    .toAbsolutePath()
                    .normalize();
            Files.createDirectories(uploadDir);

            String originalName = StringUtils.cleanPath(privateKey.getOriginalFilename() == null
                    ? "private-key"
                    : privateKey.getOriginalFilename());
            String storedName = UUID.randomUUID() + "-" + originalName;
            Path target = uploadDir.resolve(storedName).normalize();

            if (!target.startsWith(uploadDir)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid private key file name.");
            }

            privateKey.transferTo(target);

            return Map.of(
                    "success", true,
                    "fileName", originalName,
                    "privateKeyPath", target.toString()
            );
        } catch (IOException ex) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to store private key file.",
                    ex
            );
        }
    }

    @PostMapping("/imports")
    public ImportResponse importPackage(@RequestBody ImportRequest request) {
        return packageImportService.importPackage(request);
    }
}
