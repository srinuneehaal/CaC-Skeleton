package com.example.cacskeleton.service.apply.impl;

import com.example.cacskeleton.model.FileCategory;
import com.example.cacskeleton.model.PlanItem;
import com.example.cacskeleton.service.apply.PlanItemApplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ServicePlanItemApplier implements PlanItemApplier {

    private static final Logger log = LoggerFactory.getLogger(ServicePlanItemApplier.class);

    @Override
    public FileCategory supportedCategory() {
        return FileCategory.SERVICE;
    }

    @Override
    public void apply(PlanItem item) {
        log.info("[SERVICE] {} {} in scope {} from {}", item.getAction(), item.getId(), item.getScope(), item.getSource());
    }
}
