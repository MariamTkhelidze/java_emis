package com.sms.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

/**
 * Resolves project directories and web assets regardless of working directory
 * (supports running from IDE, run.sh, or project subfolder).
 */
public final class ProjectPaths {

    private static final List<String> PROJECT_PREFIXES = List.of(
            "", "student-management-system");

    private ProjectPaths() {}

    public static Path resolveDataDir() {
        return resolveDir("data").orElse(Paths.get("data").toAbsolutePath());
    }

    public static Path resolveWebDir() {
        return resolveDir("web").orElse(Paths.get("web").toAbsolutePath());
    }

    private static Optional<Path> resolveDir(String name) {
        Path cwd = Paths.get("").toAbsolutePath();
        for (String prefix : PROJECT_PREFIXES) {
            Path candidate = prefix.isEmpty()
                    ? cwd.resolve(name)
                    : cwd.resolve(prefix).resolve(name);
            if (Files.isDirectory(candidate)) {
                return Optional.of(candidate.normalize());
            }
        }
        return Optional.empty();
    }

    /** Load a web file from disk or classpath (/web/...). */
    public static byte[] loadWebFile(String fileName) throws IOException {
        Path webDir = resolveWebDir();
        Path file = webDir.resolve(fileName).normalize();
        if (file.startsWith(webDir) && Files.exists(file)) {
            return Files.readAllBytes(file);
        }
        String resourcePath = "/web/" + fileName;
        try (InputStream in = ProjectPaths.class.getResourceAsStream(resourcePath)) {
            if (in != null) {
                return in.readAllBytes();
            }
        }
        throw new IOException("Web resource not found: " + fileName
                + " (looked in " + webDir + " and classpath " + resourcePath + ")");
    }

    public static boolean webAvailable() {
        try {
            loadWebFile("index.html");
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
