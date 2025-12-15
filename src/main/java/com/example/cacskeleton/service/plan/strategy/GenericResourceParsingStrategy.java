package com.example.cacskeleton.service.plan.strategy;

import com.example.cacskeleton.config.AppPathsProperties;
import com.example.cacskeleton.model.FileCategory;
import com.example.cacskeleton.model.LoadedFile;
import com.example.cacskeleton.model.ResourceFile;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

@Component
public class GenericResourceParsingStrategy implements FileParsingStrategy {

    private static final Logger log = LoggerFactory.getLogger(GenericResourceParsingStrategy.class);
    private final ObjectMapper objectMapper;
    private final AppPathsProperties paths;

    public GenericResourceParsingStrategy(ObjectMapper objectMapper, AppPathsProperties paths) {
        this.objectMapper = objectMapper;
        this.paths = paths;
    }

    @Override
    public boolean supports(Path path) {
        return path.toString().toLowerCase(Locale.ROOT).endsWith(".json");
    }

    @Override
    public LoadedFile parse(Path path) {
        Path normalized = path.toAbsolutePath().normalize();
        ResourceFile resourceFile = readResourceFile(normalized);
        LoadedFile loaded = new LoadedFile();
        loaded.setPath(normalized);
        loaded.setPayload(resourceFile);
        loaded.setScope(resolveScope(normalized, resourceFile));
        loaded.setCategory(resolveCategory(normalized));
        return loaded;
    }

    private ResourceFile readResourceFile(Path path) {
        try {
            return objectMapper.readValue(Files.readString(path), ResourceFile.class);
        } catch (IOException e) {
            log.error("Failed to parse {}: {}", path, e.getMessage());
            return new ResourceFile();
        }
    }

    private String resolveScope(Path path, ResourceFile file) {
        if (file.getScope() != null && !file.getScope().isEmpty()) {
            return file.getScope();
        }
        Path root = Paths.get(paths.getChangedRoot()).toAbsolutePath().normalize();
        Path normalized = path.toAbsolutePath().normalize();
        int rootIndex = -1;
        for (int i = 0; i < normalized.getNameCount(); i++) {
            if (normalized.getName(i).equals(root.getFileName())) {
                rootIndex = i;
                break;
            }
        }
        if (rootIndex != -1 && rootIndex + 1 < normalized.getNameCount()) {
            return normalized.getName(rootIndex + 1).toString();
        }
        return "";
    }

    private FileCategory resolveCategory(Path path) {
        Path normalized = path.toAbsolutePath().normalize();
        Path parent = normalized.getParent();
        if (parent == null) {
            return FileCategory.GENERIC;
        }
        return FileCategory.fromDirectory(parent.getFileName().toString());
    }
}
