package com.example.cacskeleton.model;

import java.nio.file.Path;

public class LoadedFile {
    private Path path;
    private FileCategory category;
    private String scope;
    private ResourceFile payload;

    public Path getPath() {
        return path;
    }

    public void setPath(Path path) {
        this.path = path;
    }

    public FileCategory getCategory() {
        return category;
    }

    public void setCategory(FileCategory category) {
        this.category = category;
    }

    public String getScope() {
        return scope;
    }

    public void setScope(String scope) {
        this.scope = scope;
    }

    public ResourceFile getPayload() {
        return payload;
    }

    public void setPayload(ResourceFile payload) {
        this.payload = payload;
    }
}
