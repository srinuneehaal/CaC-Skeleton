package com.example.cacskeleton.service.apply.impl;

import com.example.cacskeleton.model.FileCategory;
import com.example.cacskeleton.model.PlanItem;
import com.example.cacskeleton.service.apply.PlanItemApplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class GenericPlanItemApplier implements PlanItemApplier {

    private static final Logger log = LoggerFactory.getLogger(GenericPlanItemApplier.class);

    @Override
    public FileCategory supportedCategory() {
        return FileCategory.GENERIC;
    }

    @Override
    public void apply(PlanItem item) {
        log.info("[GENERIC] {} {} in scope {} from {}", item.getAction(), item.getId(), item.getScope(), item.getSource());
    }
}
