package com.example.cacskeleton.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "app.plan.order")
public class PlanOrderingProperties {

    /**
     * Desired action ordering (create/update/delete by default).
     */
    private List<String> actions = Arrays.asList("CREATE", "UPDATE", "DELETE");

    /**
     * Desired category ordering (services first by default).
     */
    private List<String> categories = Arrays.asList("SERVICE", "DATABASE", "QUEUE", "GENERIC");

    public List<String> getActions() {
        return actions;
    }

    public void setActions(List<String> actions) {
        this.actions = actions;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories;
    }
}
