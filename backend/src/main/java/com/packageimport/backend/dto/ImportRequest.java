package com.packageimport.backend.dto;

public class ImportRequest {

    private String sourceType;
    private SourceRequest source;
    private String packageName;
    private String version;
    private Boolean exposeEndpoint = Boolean.TRUE;
    private Boolean validateChecksum = Boolean.FALSE;
    private String nexusPath;
    private String nexusRepository;
    private String packageType = "raw";
    private String notes;

    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }
    public SourceRequest getSource() { return source; }
    public void setSource(SourceRequest source) { this.source = source; }
    public String getPackageName() { return packageName; }
    public void setPackageName(String packageName) { this.packageName = packageName; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public Boolean getExposeEndpoint() { return exposeEndpoint; }
    public void setExposeEndpoint(Boolean exposeEndpoint) { this.exposeEndpoint = exposeEndpoint; }
    public Boolean getValidateChecksum() { return validateChecksum; }
    public void setValidateChecksum(Boolean validateChecksum) { this.validateChecksum = validateChecksum; }
    public String getNexusPath() { return nexusPath; }
    public void setNexusPath(String nexusPath) { this.nexusPath = nexusPath; }
    public String getNexusRepository() { return nexusRepository; }
    public void setNexusRepository(String nexusRepository) { this.nexusRepository = nexusRepository; }
    public String getPackageType() { return packageType; }
    public void setPackageType(String packageType) { this.packageType = packageType; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
