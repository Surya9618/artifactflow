package com.packageimport.backend.source;

import com.packageimport.backend.config.ApplicationProperties;
import com.packageimport.backend.dto.SourceRequest;
import com.packageimport.backend.exception.BadRequestException;
import com.packageimport.backend.model.ResolvedPackageFile;
import com.packageimport.backend.util.PathUtils;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@Component
public class NfsPackageSourceAdapter implements PackageSourceAdapter {

    private final Path nfsRoot;

    public NfsPackageSourceAdapter(ApplicationProperties properties) {
        this.nfsRoot = Path.of(properties.getStorage().getNfsRoot()).toAbsolutePath().normalize();
    }

    @Override
    public boolean supports(String sourceType) {
        return "nfs".equalsIgnoreCase(sourceType);
    }

    @Override
    public ResolvedPackageFile resolvePackage(SourceRequest sourceRequest) {
        if (sourceRequest == null || sourceRequest.getPath() == null || sourceRequest.getPath().isBlank()) {
            throw new BadRequestException("nfs source requires source.path.");
        }

        String providedPath = sourceRequest.getPath().trim();
        if (providedPath.contains(":")) {
            throw new BadRequestException(
                    "For OpenShift-friendly NFS access, provide a path relative to the mounted NFS root only, for example 'shared/sample.txt'. Do not provide 'IP:/path' values."
            );
        }

        Path packagePath = PathUtils.assertInsideRoot(nfsRoot, providedPath);

        if (!Files.exists(packagePath) || !Files.isRegularFile(packagePath)) {
            throw new BadRequestException("NFS package path does not exist: " + packagePath);
        }

        try {
            return new ResolvedPackageFile(
                    packagePath,
                    packagePath.getFileName().toString(),
                    false,
                    Map.of(
                            "type", "nfs",
                            "inputPath", providedPath,
                            "mountedRoot", nfsRoot.toString(),
                            "path", packagePath.toString(),
                            "sizeBytes", Files.size(packagePath)
                    )
            );
        } catch (IOException e) {
            throw new IllegalStateException("Failed to inspect NFS package file.", e);
        }
    }
}
