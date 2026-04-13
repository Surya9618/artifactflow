package com.packageimport.backend.dto;

public class PackageMetadataResponse {

    private String packageName;
    private String version;
    private String endpointUrl;
    private String downloadUrl;
    private String nexusRepository;
    private String nexusPath;
    private String checksumSha256;

    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getEndpointUrl() { return endpointUrl; }
    public void setEndpointUrl(String endpointUrl) { this.endpointUrl = endpointUrl; }
    public String getDownloadUrl() { return downloadUrl; }
    public void setDownloadUrl(String downloadUrl) { this.downloadUrl = downloadUrl; }
    public String getNexusRepository() { return nexusRepository; }
    public void setNexusRepository(String nexusRepository) { this.nexusRepository = nexusRepository; }
    public String getNexusPath() { return nexusPath; }
    public void setNexusPath(String nexusPath) { this.nexusPath = nexusPath; }
    public String getChecksumSha256() { return checksumSha256; }
    public void setChecksumSha256(String checksumSha256) { this.checksumSha256 = checksumSha256; }
}
