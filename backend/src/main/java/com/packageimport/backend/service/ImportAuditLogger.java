package com.packageimport.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.packageimport.backend.model.ImportRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ImportAuditLogger {

    private static final Logger AUDIT_LOG = LoggerFactory.getLogger("com.packageimport.backend.audit.ImportAudit");

    private final ObjectMapper objectMapper;

    public ImportAuditLogger(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void logSavedImport(ImportRecord record) {
        AUDIT_LOG.info(buildLine(record));
    }

    private String buildLine(ImportRecord record) {
        return "event=import_saved"
                + " importId=" + safe(record.getId())
                + " importedByUserId=" + safe(record.getImportedByUserId())
                + " importedByUsername=" + quote(record.getImportedByUsername())
                + " packageName=" + safe(record.getPackageName())
                + " version=" + safe(record.getVersion())
                + " packageType=" + safe(record.getPackageType())
                + " sourceType=" + safe(record.getSourceType())
                + " nexusRepository=" + safe(record.getNexusRepository())
                + " nexusPath=" + quote(record.getNexusPath())
                + " nexusUrl=" + quote(record.getNexusUrl())
                + " endpointPath=" + quote(record.getEndpointPath())
                + " endpointUrl=" + quote(record.getEndpointUrl())
                + " checksumSha256=" + safe(record.getChecksumSha256())
                + " validateChecksum=" + record.isValidateChecksum()
                + " importedAt=" + safe(String.valueOf(record.getImportedAt()))
                + " sourceDetails=" + quote(writeJson(record.getSourceDetails()));
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "-" : value.replaceAll("\\s+", "_");
    }

    private String quote(String value) {
        if (value == null || value.isBlank()) {
            return "\"-\"";
        }
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            return "{\"serializationError\":\"" + exception.getMessage().replace("\"", "\\\"") + "\"}";
        }
    }
}
