package com.example.cacskeleton.repository;

import com.example.cacskeleton.config.AppPathsProperties;
import com.example.cacskeleton.exception.StateUpdateException;
import com.example.cacskeleton.model.StateSnapshot;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Repository
public class FileSystemStateRepository implements StateRepository {

    private static final Logger log = LoggerFactory.getLogger(FileSystemStateRepository.class);
    private final ObjectMapper objectMapper;
    private final AppPathsProperties paths;

    public FileSystemStateRepository(ObjectMapper objectMapper, AppPathsProperties paths) {
        this.objectMapper = objectMapper;
        this.paths = paths;
    }

    @Override
    public StateSnapshot load() {
        Path statePath = Paths.get(paths.getStateFile()).toAbsolutePath().normalize();
        if (!Files.exists(statePath)) {
            log.info("State file {} not found; starting with empty state", statePath);
            return new StateSnapshot();
        }
        try {
            return objectMapper.readValue(statePath.toFile(), StateSnapshot.class);
        } catch (IOException e) {
            throw new StateUpdateException("Failed to read state from " + statePath, e);
        }
    }

    @Override
    public void save(StateSnapshot snapshot) {
        Path statePath = Paths.get(paths.getStateFile()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(statePath.getParent());
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(statePath.toFile(), snapshot);
            log.info("Persisted state to {}", statePath);
        } catch (IOException e) {
            throw new StateUpdateException("Failed to write state to " + statePath, e);
        }
    }
}
