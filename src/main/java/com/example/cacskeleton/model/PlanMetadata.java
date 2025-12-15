package com.example.cacskeleton.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class PlanMetadata {
    private Instant generatedAt = Instant.now();
    private long baseStateVersion;
    private List<String> sources = new ArrayList<>();

    public Instant getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(Instant generatedAt) {
        this.generatedAt = generatedAt;
    }

    public long getBaseStateVersion() {
        return baseStateVersion;
    }

    public void setBaseStateVersion(long baseStateVersion) {
        this.baseStateVersion = baseStateVersion;
    }

    public List<String> getSources() {
        return sources;
    }

    public void setSources(List<String> sources) {
        this.sources = sources == null ? new ArrayList<>() : new ArrayList<>(sources);
    }
}
