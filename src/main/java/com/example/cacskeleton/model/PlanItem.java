package com.example.cacskeleton.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class PlanItem {
    private Action action;
    private FileCategory category;
    private String scope;
    private String id;
    private String source;
    private ResourceSpec before;
    private ResourceSpec after;

    public PlanItem() {
    }

    public PlanItem(Action action,
                    FileCategory category,
                    String scope,
                    String id,
                    String source,
                    ResourceSpec before,
                    ResourceSpec after) {
        this.action = action;
        this.category = category;
        this.scope = scope;
        this.id = id;
        this.source = source;
        this.before = before;
        this.after = after;
    }

    public Action getAction() {
        return action;
    }

    public void setAction(Action action) {
        this.action = action;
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

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public ResourceSpec getBefore() {
        return before;
    }

    public void setBefore(ResourceSpec before) {
        this.before = before;
    }

    public ResourceSpec getAfter() {
        return after;
    }

    public void setAfter(ResourceSpec after) {
        this.after = after;
    }

    public String getKey() {
        return category + "/" + scope + "/" + id;
    }
}
