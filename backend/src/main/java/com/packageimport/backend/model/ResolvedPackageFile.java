package com.packageimport.backend.model;

import java.nio.file.Path;
import java.util.Map;

public class ResolvedPackageFile {

    private final Path filePath;
    private final String fileName;
    private final boolean cleanupRequired;
    private final Map<String, Object> sourceDetails;

    public ResolvedPackageFile(Path filePath, String fileName, boolean cleanupRequired, Map<String, Object> sourceDetails) {
        this.filePath = filePath;
        this.fileName = fileName;
        this.cleanupRequired = cleanupRequired;
        this.sourceDetails = sourceDetails;
    }

    public Path getFilePath() { return filePath; }
    public String getFileName() { return fileName; }
    public boolean isCleanupRequired() { return cleanupRequired; }
    public Map<String, Object> getSourceDetails() { return sourceDetails; }
}
