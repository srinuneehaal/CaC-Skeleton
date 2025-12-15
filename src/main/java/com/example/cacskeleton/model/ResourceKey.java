package com.example.cacskeleton.model;

import java.util.Objects;

public final class ResourceKey {
    private final FileCategory category;
    private final String scope;
    private final String id;

    public ResourceKey(FileCategory category, String scope, String id) {
        this.category = category;
        this.scope = scope == null ? "" : scope;
        this.id = id;
    }

    public FileCategory getCategory() {
        return category;
    }

    public String getScope() {
        return scope;
    }

    public String getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ResourceKey that = (ResourceKey) o;
        return category == that.category && Objects.equals(scope, that.scope) && Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(category, scope, id);
    }

    @Override
    public String toString() {
        return category + "/" + scope + "/" + id;
    }
}
