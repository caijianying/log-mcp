package com.example.logmcp.security;

import java.nio.file.Path;
import java.nio.file.Paths;

public class PathValidator {

    public static void validateLogFilePath(String filePath, String logRootPath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new IllegalArgumentException("File path cannot be empty");
        }

        // Check for path traversal attempts
        if (filePath.contains("..")) {
            throw new IllegalArgumentException("Path traversal not allowed");
        }

        // Ensure path is within log root
        Path fullPath = Paths.get(logRootPath, filePath).normalize();
        Path rootPath = Paths.get(logRootPath).normalize();

        if (!fullPath.startsWith(rootPath)) {
            throw new IllegalArgumentException("Path must be within log root directory");
        }

        // Check file extension
        if (!filePath.endsWith(".log")) {
            throw new IllegalArgumentException("Only .log files are allowed");
        }
    }

    public static String buildFullPath(String logRootPath, String relativePath) {
        validateLogFilePath(relativePath, logRootPath);
        return Paths.get(logRootPath, relativePath).toString();
    }
}