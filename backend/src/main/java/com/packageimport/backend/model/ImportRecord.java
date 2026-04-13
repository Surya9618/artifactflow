package com.packageimport.backend.model;

import java.time.Instant;
import java.util.Map;

public class ImportRecord {

    private String id;
    private String packageName;
    private String version;
    private String packageType;
    private String sourceType;
    private String endpointKey;
    private String endpointPath;
    private String endpointUrl;
    private String nexusRepository;
    private String nexusPath;
    private String nexusUrl;
    private String checksumSha256;
    private boolean validateChecksum;
    private String notes;
    private String importedByUserId;
    private String importedByUsername;
    private Instant importedAt;
    private Map<String, Object> sourceDetails;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getPackageType() { return packageType; }
    public void setPackageType(String packageType) { this.packageType = packageType; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public String getEndpointKey() { return endpointKey; }
    public void setEndpointKey(String endpointKey) { this.endpointKey = endpointKey; }
    public String getEndpointPath() { return endpointPath; }
    public void setEndpointPath(String endpointPath) { this.endpointPath = endpointPath; }
    public String getEndpointUrl() { return endpointUrl; }
    public void setEndpointUrl(String endpointUrl) { this.endpointUrl = endpointUrl; }
    public String getNexusRepository() { return nexusRepository; }
    public void setNexusRepository(String nexusRepository) { this.nexusRepository = nexusRepository; }
    public String getNexusPath() { return nexusPath; }
    public void setNexusPath(String nexusPath) { this.nexusPath = nexusPath; }
    public String getNexusUrl() { return nexusUrl; }
    public void setNexusUrl(String nexusUrl) { this.nexusUrl = nexusUrl; }
    public String getChecksumSha256() { return checksumSha256; }
    public void setChecksumSha256(String checksumSha256) { this.checksumSha256 = checksumSha256; }
    public boolean isValidateChecksum() { return validateChecksum; }
    public void setValidateChecksum(boolean validateChecksum) { this.validateChecksum = validateChecksum; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public String getImportedByUserId() { return importedByUserId; }
    public void setImportedByUserId(String importedByUserId) { this.importedByUserId = importedByUserId; }
    public String getImportedByUsername() { return importedByUsername; }
    public void setImportedByUsername(String importedByUsername) { this.importedByUsername = importedByUsername; }
    public Instant getImportedAt() { return importedAt; }
    public void setImportedAt(Instant importedAt) { this.importedAt = importedAt; }
    public Map<String, Object> getSourceDetails() { return sourceDetails; }
    public void setSourceDetails(Map<String, Object> sourceDetails) { this.sourceDetails = sourceDetails; }
}
