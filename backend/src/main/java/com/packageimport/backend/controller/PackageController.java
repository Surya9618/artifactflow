package com.packageimport.backend.controller;

import com.packageimport.backend.dto.PackageMetadataResponse;
import com.packageimport.backend.exception.NotFoundException;
import com.packageimport.backend.model.ImportRecord;
import com.packageimport.backend.service.PackageImportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/packages")
public class PackageController {

    private final PackageImportService packageImportService;

    public PackageController(PackageImportService packageImportService) {
        this.packageImportService = packageImportService;
    }

    @GetMapping("/{packageName}/{version}")
    public ResponseEntity<?> getPackage(
            @PathVariable String packageName,
            @PathVariable String version,
            @RequestParam(name = "metadata", defaultValue = "false") boolean metadata
    ) {
        ImportRecord record = packageImportService.findByPackage(packageName, version)
                .orElseThrow(() -> new NotFoundException("Package endpoint not found."));

        if (record.getEndpointPath() == null) {
            throw new NotFoundException("Package endpoint is not exposed for this import.");
        }

        if (metadata) {
            PackageMetadataResponse response = new PackageMetadataResponse();
            response.setPackageName(record.getPackageName());
            response.setVersion(record.getVersion());
            response.setEndpointUrl(record.getEndpointUrl());
            response.setDownloadUrl(record.getNexusUrl());
            response.setNexusRepository(record.getNexusRepository());
            response.setNexusPath(record.getNexusPath());
            response.setChecksumSha256(record.getChecksumSha256());
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, URI.create(record.getNexusUrl()).toString())
                .build();
    }
}
