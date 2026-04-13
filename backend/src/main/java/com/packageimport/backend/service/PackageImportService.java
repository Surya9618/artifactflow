package com.packageimport.backend.service;

import com.packageimport.backend.config.ApplicationProperties;
import com.packageimport.backend.dto.ImportRequest;
import com.packageimport.backend.dto.ImportResponse;
import com.packageimport.backend.exception.BadRequestException;
import com.packageimport.backend.model.ImportRecord;
import com.packageimport.backend.model.ResolvedPackageFile;
import com.packageimport.backend.security.AuthenticatedUser;
import com.packageimport.backend.security.CurrentUserService;
import com.packageimport.backend.source.PackageSourceAdapter;
import com.packageimport.backend.util.PathUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PackageImportService {

    private static final Logger log = LoggerFactory.getLogger(PackageImportService.class);

    private final List<PackageSourceAdapter> sourceAdapters;
    private final NexusService nexusService;
    private final ImportRegistryService importRegistryService;
    private final ApplicationProperties properties;
    private final ChecksumService checksumService;
    private final ImportAuditLogger importAuditLogger;
    private final CurrentUserService currentUserService;

    public PackageImportService(
            List<PackageSourceAdapter> sourceAdapters,
            NexusService nexusService,
            ImportRegistryService importRegistryService,
            ApplicationProperties properties,
            ChecksumService checksumService,
            ImportAuditLogger importAuditLogger,
            CurrentUserService currentUserService
    ) {
        this.sourceAdapters = sourceAdapters;
        this.nexusService = nexusService;
        this.importRegistryService = importRegistryService;
        this.properties = properties;
        this.checksumService = checksumService;
        this.importAuditLogger = importAuditLogger;
        this.currentUserService = currentUserService;
    }

    public ImportResponse importPackage(ImportRequest request) {
        validateRequest(request);
        AuthenticatedUser currentUser = currentUserService.getCurrentUser();
        log.info("Starting package import userId={} username=\"{}\" package={} version={} sourceType={}",
                currentUser.getUserId(), currentUser.getUsername(),
                request.getPackageName(), request.getVersion(), request.getSourceType());

        PackageSourceAdapter adapter = resolveAdapter(request.getSourceType());
        log.info("Resolved source adapter={} for sourceType={}", adapter.getClass().getSimpleName(), request.getSourceType());
        ResolvedPackageFile packageFile = adapter.resolvePackage(request.getSource());
        log.info("Resolved source package file={} cleanupRequired={}",
                packageFile.getFilePath(), packageFile.isCleanupRequired());

        try {
            String checksum = checksumService.sha256(packageFile.getFilePath());
            String endpointKey = buildEndpointKey(request.getPackageName(), request.getVersion());
            String endpointPath = Boolean.TRUE.equals(request.getExposeEndpoint()) ? "/api/packages/" + endpointKey : null;
            String endpointUrl = endpointPath == null ? null : trimTrailingSlash(properties.getPackageEndpointBaseUrl()) + endpointPath;
            String nexusPath = buildNexusPath(request, packageFile.getFileName());

            NexusService.UploadResult uploadResult = nexusService.uploadRawPackage(
                    packageFile.getFilePath(),
                    nexusPath,
                    request.getNexusRepository(),
                    request.getPackageName(),
                    request.getVersion()
            );

            ImportRecord record = new ImportRecord();
            record.setId(UUID.randomUUID().toString());
            record.setPackageName(request.getPackageName());
            record.setVersion(request.getVersion());
            record.setPackageType("raw");
            record.setSourceType(request.getSourceType().trim().toLowerCase());
            record.setEndpointKey(endpointKey);
            record.setEndpointPath(endpointPath);
            record.setEndpointUrl(endpointUrl);
            record.setNexusRepository(uploadResult.getRepository());
            record.setNexusPath(uploadResult.getNexusPath());
            record.setNexusUrl(uploadResult.getUploadUrl());
            record.setChecksumSha256(checksum);
            record.setValidateChecksum(Boolean.TRUE.equals(request.getValidateChecksum()));
            record.setNotes(request.getNotes());
            record.setImportedByUserId(currentUser.getUserId());
            record.setImportedByUsername(currentUser.getUsername());
            record.setImportedAt(Instant.now());
            record.setSourceDetails(packageFile.getSourceDetails());
            importRegistryService.save(record);
            importAuditLogger.logSavedImport(record);
            log.info("Completed package import userId={} username=\"{}\" package={} version={} nexusRepository={} nexusPath={}",
                    currentUser.getUserId(), currentUser.getUsername(),
                    record.getPackageName(), record.getVersion(), record.getNexusRepository(), record.getNexusPath());

            ImportResponse response = new ImportResponse();
            response.setSuccess(true);
            response.setPackageName(record.getPackageName());
            response.setVersion(record.getVersion());
            response.setEndpointPath(record.getEndpointPath());
            response.setEndpointUrl(record.getEndpointUrl());
            response.setChecksumSha256(record.getChecksumSha256());
            response.setPackageType(record.getPackageType());
            response.setValidateChecksum(record.isValidateChecksum());
            response.setSource(record.getSourceDetails());

            ImportResponse.NexusResponse nexus = new ImportResponse.NexusResponse();
            nexus.setRepository(record.getNexusRepository());
            nexus.setPath(record.getNexusPath());
            nexus.setUrl(record.getNexusUrl());
            response.setNexus(nexus);
            return response;
        } finally {
            if (packageFile.isCleanupRequired()) {
                try {
                    Files.deleteIfExists(packageFile.getFilePath());
                    log.info("Deleted temporary package file={}", packageFile.getFilePath());
                } catch (IOException ignored) {
                    log.warn("Failed to delete temporary package file={}", packageFile.getFilePath(), ignored);
                }
            }
        }
    }

    public List<ImportRecord> listImports() {
        return importRegistryService.listImports();
    }

    public Optional<ImportRecord> findByPackage(String packageName, String version) {
        return importRegistryService.findByEndpointKey(buildEndpointKey(packageName, version));
    }

    private PackageSourceAdapter resolveAdapter(String sourceType) {
        return sourceAdapters.stream()
                .filter(adapter -> adapter.supports(sourceType))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Unsupported sourceType. Use 'nfs' or 'sftp'."));
    }

    private void validateRequest(ImportRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required.");
        }
        if (request.getPackageName() == null || request.getPackageName().isBlank()) {
            throw new BadRequestException("packageName is required.");
        }
        if (request.getVersion() == null || request.getVersion().isBlank()) {
            throw new BadRequestException("version is required.");
        }
        if (request.getSourceType() == null || request.getSourceType().isBlank()) {
            throw new BadRequestException("sourceType is required.");
        }
        if (request.getPackageType() != null && !"raw".equalsIgnoreCase(request.getPackageType())) {
            throw new BadRequestException("This backend currently supports packageType=raw only.");
        }
    }

    private String buildNexusPath(ImportRequest request, String fileName) {
        if (request.getNexusPath() != null && !request.getNexusPath().isBlank()) {
            return request.getNexusPath();
        }
        return PathUtils.sanitizeSegment(request.getPackageName())
                + "/" + PathUtils.sanitizeSegment(request.getVersion())
                + "/" + PathUtils.sanitizeSegment(fileName);
    }

    private String buildEndpointKey(String packageName, String version) {
        return PathUtils.sanitizeSegment(packageName) + "/" + PathUtils.sanitizeSegment(version);
    }

    private String trimTrailingSlash(String value) {
        return value == null ? "" : value.replaceAll("/+$", "");
    }
}
