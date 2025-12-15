package com.example.cacskeleton.service.plan;

import com.example.cacskeleton.config.AppPathsProperties;
import com.example.cacskeleton.exception.PlanBuildException;
import com.example.cacskeleton.model.MasterPlan;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class PlanWriter {

    private static final Logger log = LoggerFactory.getLogger(PlanWriter.class);
    private final ObjectMapper objectMapper;
    private final AppPathsProperties paths;

    public PlanWriter(ObjectMapper objectMapper, AppPathsProperties paths) {
        this.objectMapper = objectMapper;
        this.paths = paths;
    }

    public Path write(MasterPlan plan) {
        Path planPath = Paths.get(paths.getPlanDir(), "masterplan.json").toAbsolutePath().normalize();
        try {
            Files.createDirectories(planPath.getParent());
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(planPath.toFile(), plan);
            log.info("Wrote master plan to {}", planPath);
            return planPath;
        } catch (IOException e) {
            throw new PlanBuildException("Failed to write plan to " + planPath, e);
        }
    }
}
