package com.example.cacskeleton.service.apply;

import com.example.cacskeleton.config.AppPathsProperties;
import com.example.cacskeleton.exception.PlanApplyException;
import com.example.cacskeleton.model.MasterPlan;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class PlanReader {

    private final ObjectMapper objectMapper;
    private final AppPathsProperties paths;

    public PlanReader(ObjectMapper objectMapper, AppPathsProperties paths) {
        this.objectMapper = objectMapper;
        this.paths = paths;
    }

    public MasterPlan read() {
        Path planPath = Paths.get(paths.getPlanDir(), "masterplan.json").toAbsolutePath().normalize();
        if (!Files.exists(planPath)) {
            throw new PlanApplyException("Plan file not found at " + planPath);
        }
        try {
            return objectMapper.readValue(planPath.toFile(), MasterPlan.class);
        } catch (IOException e) {
            throw new PlanApplyException("Failed to read plan from " + planPath, e);
        }
    }
}
