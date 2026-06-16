package com.lms.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

public final class ProjectPaths {

    private static final List<String> PREFIXES = List.of("lms", "");

    private ProjectPaths() {}

    public static Path resolveDataDir() {
        Path cwd = Paths.get("").toAbsolutePath();
        for (String prefix : PREFIXES) {
            Path candidate = prefix.isEmpty() ? cwd.resolve("data") : cwd.resolve(prefix).resolve("data");
            if (Files.isDirectory(candidate)) return candidate.normalize();
        }
        Path fallback = cwd.resolve("lms").resolve("data");
        try { Files.createDirectories(fallback); } catch (Exception ignored) {}
        return fallback;
    }

    public static Path resolveWebDir() {
        Path cwd = Paths.get("").toAbsolutePath();
        for (String prefix : PREFIXES) {
            Path candidate = prefix.isEmpty() ? cwd.resolve("web") : cwd.resolve(prefix).resolve("web");
            if (Files.isDirectory(candidate)) return candidate.normalize();
        }
        return cwd.resolve("lms").resolve("web");
    }

    public static byte[] loadWebFile(String fileName) throws IOException {
        Path webDir = resolveWebDir();
        Path file = webDir.resolve(fileName).normalize();
        if (file.startsWith(webDir) && Files.exists(file)) {
            return Files.readAllBytes(file);
        }
        try (InputStream in = ProjectPaths.class.getResourceAsStream("/web/" + fileName)) {
            if (in != null) return in.readAllBytes();
        }
        throw new IOException("Web file not found: " + fileName);
    }
}
