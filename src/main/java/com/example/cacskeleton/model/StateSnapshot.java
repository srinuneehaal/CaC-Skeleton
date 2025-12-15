package com.example.cacskeleton.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.*;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class StateSnapshot {
    private StateMetadata metadata = new StateMetadata();
    private List<StateResource> resources = new ArrayList<>();

    public StateMetadata getMetadata() {
        return metadata;
    }

    public void setMetadata(StateMetadata metadata) {
        this.metadata = metadata;
    }

    public List<StateResource> getResources() {
        return resources;
    }

    public void setResources(List<StateResource> resources) {
        this.resources = resources == null ? new ArrayList<>() : new ArrayList<>(resources);
    }

    public Map<ResourceKey, ResourceSpec> asMap() {
        Map<ResourceKey, ResourceSpec> map = new HashMap<>();
        for (StateResource resource : resources) {
            if (resource == null || resource.getSpec() == null || resource.getSpec().getId() == null) {
                continue;
            }
            map.put(resource.toKey(), resource.getSpec());
        }
        return map;
    }

    public void replaceFromMap(Map<ResourceKey, ResourceSpec> updated) {
        List<StateResource> rebuilt = new ArrayList<>();
        for (Map.Entry<ResourceKey, ResourceSpec> entry : updated.entrySet()) {
            StateResource stateResource = new StateResource();
            stateResource.setCategory(entry.getKey().getCategory());
            stateResource.setScope(entry.getKey().getScope());
            stateResource.setSpec(entry.getValue());
            rebuilt.add(stateResource);
        }
        this.resources = rebuilt;
    }
}
