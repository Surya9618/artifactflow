package com.packageimport.backend.dto;

import java.util.Map;

public class ImportResponse {

    private boolean success;
    private String packageName;
    private String version;
    private String endpointPath;
    private String endpointUrl;
    private String checksumSha256;
    private NexusResponse nexus;
    private String packageType;
    private boolean validateChecksum;
    private Map<String, Object> source;

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public String getEndpointPath() { return endpointPath; }
    public void setEndpointPath(String endpointPath) { this.endpointPath = endpointPath; }
    public String getEndpointUrl() { return endpointUrl; }
    public void setEndpointUrl(String endpointUrl) { this.endpointUrl = endpointUrl; }
    public String getChecksumSha256() { return checksumSha256; }
    public void setChecksumSha256(String checksumSha256) { this.checksumSha256 = checksumSha256; }
    public NexusResponse getNexus() { return nexus; }
    public void setNexus(NexusResponse nexus) { this.nexus = nexus; }
    public String getPackageType() { return packageType; }
    public void setPackageType(String packageType) { this.packageType = packageType; }
    public boolean isValidateChecksum() { return validateChecksum; }
    public void setValidateChecksum(boolean validateChecksum) { this.validateChecksum = validateChecksum; }
    public Map<String, Object> getSource() { return source; }
    public void setSource(Map<String, Object> source) { this.source = source; }

    public static class NexusResponse {
        private String repository;
        private String path;
        private String url;

        public String getRepository() { return repository; }
        public void setRepository(String repository) { this.repository = repository; }
        public String getPath() { return path; }
        public void setPath(String path) { this.path = path; }
        public String getUrl() { return url; }
        public void setUrl(String url) { this.url = url; }
    }
}
