package com.packageimport.backend.util;

import com.packageimport.backend.exception.BadRequestException;

import java.nio.file.Path;

public final class PathUtils {

    private PathUtils() {
    }

    public static String sanitizeSegment(String value) {
        return String.valueOf(value == null ? "" : value)
                .trim()
                .replaceAll("[^a-zA-Z0-9._-]+", "-")
                .replaceAll("^-+|-+$", "");
    }

    public static Path assertInsideRoot(Path root, String targetPath) {
        Path absoluteRoot = root.toAbsolutePath().normalize();
        Path absoluteTarget = absoluteRoot.resolve(targetPath).normalize();

        if (!absoluteTarget.startsWith(absoluteRoot)) {
            throw new BadRequestException(
                    String.format("Path '%s' is outside allowed root '%s'.", absoluteTarget, absoluteRoot)
            );
        }

        return absoluteTarget;
    }
}
