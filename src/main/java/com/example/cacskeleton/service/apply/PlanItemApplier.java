package com.example.cacskeleton.service.apply;

import com.example.cacskeleton.model.FileCategory;
import com.example.cacskeleton.model.PlanItem;

public interface PlanItemApplier {
    FileCategory supportedCategory();

    void apply(PlanItem item);
}
