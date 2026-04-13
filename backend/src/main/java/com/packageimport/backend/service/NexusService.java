package com.packageimport.backend.service;

import com.packageimport.backend.config.ApplicationProperties;
import com.packageimport.backend.exception.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

@Service
public class NexusService {

    private static final Logger log = LoggerFactory.getLogger(NexusService.class);

    private final ApplicationProperties properties;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public NexusService(ApplicationProperties properties) {
        this.properties = properties;
    }

    public UploadResult uploadRawPackage(Path filePath, String nexusPath, String repository, String packageName, String version) {
        String baseUrl = trimTrailingSlash(properties.getNexus().getBaseUrl());
        String resolvedRepository = repository == null || repository.isBlank()
                ? properties.getNexus().getRepository()
                : repository;

        if (baseUrl.isBlank()) {
            throw new BadRequestException("app.nexus.base-url must be configured.");
        }
        if (resolvedRepository == null || resolvedRepository.isBlank()) {
            throw new BadRequestException("Nexus repository is required.");
        }

        String normalizedPath = String.valueOf(nexusPath).replaceFirst("^/+", "");
        String uploadUrl = baseUrl + "/repository/" + resolvedRepository + "/" + normalizedPath;
        log.info("Uploading package to Nexus repository={} path={} url={}", resolvedRepository, normalizedPath, uploadUrl);

        try {
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(uploadUrl))
                    .header("Content-Type", "application/octet-stream")
                    .header("X-Package-Name", packageName)
                    .header("X-Package-Version", version)
                    .PUT(HttpRequest.BodyPublishers.ofFile(filePath));

            String authHeader = buildBasicAuthHeader(properties.getNexus().getUsername(), properties.getNexus().getPassword());
            if (authHeader != null) {
                requestBuilder.header("Authorization", authHeader);
            }

            HttpResponse<String> response = httpClient.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.error("Nexus upload failed with status={} body={}", response.statusCode(), response.body());
                throw new IllegalStateException("Nexus upload failed with " + response.statusCode() + ": " + response.body());
            }

            log.info("Nexus upload succeeded for package={} version={} repository={} path={}",
                    packageName, version, resolvedRepository, normalizedPath);
            return new UploadResult(uploadUrl, resolvedRepository, normalizedPath, Files.size(filePath));
        } catch (IOException e) {
            log.error("I/O failure while uploading package to Nexus url={}: {}", uploadUrl, e.getMessage(), e);
            throw new IllegalStateException("Failed to upload package to Nexus.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while uploading package to Nexus url={}: {}", uploadUrl, e.getMessage(), e);
            throw new IllegalStateException("Interrupted while uploading package to Nexus.", e);
        }
    }

    private String trimTrailingSlash(String value) {
        return value == null ? "" : value.replaceAll("/+$", "");
    }

    private String buildBasicAuthHeader(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return null;
        }
        String value = Base64.getEncoder().encodeToString((username + ":" + password).getBytes());
        return "Basic " + value;
    }

    public static class UploadResult {
        private final String uploadUrl;
        private final String repository;
        private final String nexusPath;
        private final long sizeBytes;

        public UploadResult(String uploadUrl, String repository, String nexusPath, long sizeBytes) {
            this.uploadUrl = uploadUrl;
            this.repository = repository;
            this.nexusPath = nexusPath;
            this.sizeBytes = sizeBytes;
        }

        public String getUploadUrl() { return uploadUrl; }
        public String getRepository() { return repository; }
        public String getNexusPath() { return nexusPath; }
        public long getSizeBytes() { return sizeBytes; }
    }
}
