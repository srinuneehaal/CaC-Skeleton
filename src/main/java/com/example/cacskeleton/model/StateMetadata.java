package com.example.cacskeleton.model;

import java.time.Instant;

public class StateMetadata {
    private long version = 0L;
    private Instant updatedAt = Instant.now();

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
