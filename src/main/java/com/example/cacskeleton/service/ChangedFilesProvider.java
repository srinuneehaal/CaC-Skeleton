package com.example.cacskeleton.service;

import com.example.cacskeleton.config.AppPathsProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class ChangedFilesProvider {

    private static final Logger log = LoggerFactory.getLogger(ChangedFilesProvider.class);
    private final AppPathsProperties paths;

    public ChangedFilesProvider(AppPathsProperties paths) {
        this.paths = paths;
    }

    public List<Path> loadChangedFiles() {
        List<Path> explicit = fromEnvironment();
        if (!explicit.isEmpty()) {
            return explicit;
        }
        return scanChangedRoot();
    }

    private List<Path> fromEnvironment() {
        String raw = System.getenv("CHANGED_FILES");
        if (raw == null || raw.trim().isEmpty()) {
            return List.of();
        }
        List<Path> paths = new ArrayList<>();
        for (String part : raw.trim().split("\\s+")) {
            Path path = Paths.get(part).toAbsolutePath().normalize();
            if (Files.exists(path)) {
                paths.add(path);
            } else {
                log.warn("Skipping missing changed file path {}", path);
            }
        }
        return paths;
    }

    private List<Path> scanChangedRoot() {
        Path root = Paths.get(paths.getChangedRoot()).toAbsolutePath().normalize();
        if (!Files.exists(root)) {
            log.warn("Changed files root {} does not exist; nothing to plan", root);
            return List.of();
        }
        try (Stream<Path> stream = Files.walk(root, FileVisitOption.FOLLOW_LINKS)) {
            return stream
                    .filter(p -> p.toString().toLowerCase(Locale.ROOT).endsWith(".json"))
                    .sorted(Comparator.comparing(Path::toString))
                    .collect(Collectors.toList());
        } catch (IOException e) {
            log.error("Failed to scan changed files under {}: {}", root, e.getMessage());
            return List.of();
        }
    }
}
