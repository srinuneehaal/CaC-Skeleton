package com.example.cacskeleton.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class StateResource {
    private FileCategory category;
    private String scope;
    private ResourceSpec spec;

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

    public ResourceSpec getSpec() {
        return spec;
    }

    public void setSpec(ResourceSpec spec) {
        this.spec = spec;
    }

    public ResourceKey toKey() {
        return new ResourceKey(category, scope, spec == null ? null : spec.getId());
    }
}
