package com.example.cacskeleton.service.plan;

import com.example.cacskeleton.config.PlanOrderingProperties;
import com.example.cacskeleton.model.Action;
import com.example.cacskeleton.model.FileCategory;
import com.example.cacskeleton.model.MasterPlan;
import com.example.cacskeleton.model.PlanItem;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class PlanOrderingRuleEngine {

    private final PlanOrderingProperties properties;
    private final Map<String, Integer> actionOrderIndex = new ConcurrentHashMap<>();
    private final Map<String, Integer> categoryOrderIndex = new ConcurrentHashMap<>();

    public PlanOrderingRuleEngine(PlanOrderingProperties properties) {
        this.properties = properties;
        hydrateIndexes();
    }

    public MasterPlan applyOrdering(MasterPlan masterPlan) {
        List<PlanItem> sorted = new ArrayList<>(masterPlan.getItems());
        sorted.sort(planComparator());
        MasterPlan ordered = new MasterPlan();
        ordered.setMetadata(masterPlan.getMetadata());
        ordered.setItems(sorted);
        return ordered;
    }

    private Comparator<PlanItem> planComparator() {
        return Comparator
                .comparingInt((PlanItem item) -> categoryOrderIndex.getOrDefault(item.getCategory().name(), Integer.MAX_VALUE))
                .thenComparingInt(item -> actionOrderIndex.getOrDefault(item.getAction().name(), Integer.MAX_VALUE))
                .thenComparing(PlanItem::getScope, Comparator.nullsLast(String::compareTo))
                .thenComparing(PlanItem::getId, Comparator.nullsLast(String::compareTo));
    }

    private void hydrateIndexes() {
        actionOrderIndex.clear();
        categoryOrderIndex.clear();
        int i = 0;
        for (String action : properties.getActions()) {
            actionOrderIndex.put(action.toUpperCase(Locale.ROOT), i++);
        }
        i = 0;
        for (String category : properties.getCategories()) {
            categoryOrderIndex.put(category.toUpperCase(Locale.ROOT), i++);
        }
        // fall back to defaults if not configured
        for (Action action : Action.values()) {
            actionOrderIndex.putIfAbsent(action.name(), i++);
        }
        for (FileCategory category : FileCategory.values()) {
            categoryOrderIndex.putIfAbsent(category.name(), i++);
        }
    }
}
