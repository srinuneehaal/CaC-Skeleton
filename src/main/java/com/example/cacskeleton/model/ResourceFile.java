package com.example.cacskeleton.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResourceFile {

    private Map<String, Object> metadata = new HashMap<>();
    private List<ResourceSpec> resources = new ArrayList<>();

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata == null ? new HashMap<>() : new HashMap<>(metadata);
    }

    public List<ResourceSpec> getResources() {
        return resources;
    }

    public void setResources(List<ResourceSpec> resources) {
        this.resources = resources == null ? new ArrayList<>() : new ArrayList<>(resources);
    }

    public String getScope() {
        Object scope = metadata.get("scope");
        return scope == null ? "" : scope.toString();
    }
}
