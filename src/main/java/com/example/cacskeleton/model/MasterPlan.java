package com.example.cacskeleton.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class MasterPlan {
    private PlanMetadata metadata = new PlanMetadata();
    private List<PlanItem> items = new ArrayList<>();

    public PlanMetadata getMetadata() {
        return metadata;
    }

    public void setMetadata(PlanMetadata metadata) {
        this.metadata = metadata;
    }

    public List<PlanItem> getItems() {
        return items;
    }

    public void setItems(List<PlanItem> items) {
        this.items = items == null ? new ArrayList<>() : new ArrayList<>(items);
    }

    public void addItem(PlanItem item) {
        this.items.add(item);
    }
}
