package com.example.cacskeleton.service;

import com.example.cacskeleton.exception.MissingApplierException;
import com.example.cacskeleton.exception.PlanApplyException;
import com.example.cacskeleton.model.Action;
import com.example.cacskeleton.model.FileCategory;
import com.example.cacskeleton.model.MasterPlan;
import com.example.cacskeleton.model.PlanItem;
import com.example.cacskeleton.model.ResourceKey;
import com.example.cacskeleton.model.ResourceSpec;
import com.example.cacskeleton.model.StateSnapshot;
import com.example.cacskeleton.service.apply.PlanItemApplier;
import com.example.cacskeleton.service.apply.PlanReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PlanApplyService {

    private static final Logger log = LoggerFactory.getLogger(PlanApplyService.class);

    private final PlanReader planReader;
    private final StateService stateService;
    private final Map<FileCategory, PlanItemApplier> appliers;

    public PlanApplyService(PlanReader planReader,
                            StateService stateService,
                            List<PlanItemApplier> discoveredAppliers) {
        this.planReader = planReader;
        this.stateService = stateService;
        this.appliers = discoveredAppliers.stream()
                .collect(Collectors.toMap(PlanItemApplier::supportedCategory, applier -> applier,
                        (a, b) -> a, () -> new EnumMap<>(FileCategory.class)));
    }

    public void applyPlan() {
        MasterPlan masterPlan = readMasterPlan();
        if (masterPlan.getItems().isEmpty()) {
            log.info("Master plan is empty; nothing to apply.");
            return;
        }

        StateSnapshot state = stateService.loadState();
        Map<ResourceKey, ResourceSpec> index = state.asMap();
        log.info("Applying {} plan item(s)", masterPlan.getItems().size());
        for (PlanItem item : masterPlan.getItems()) {
            try {
                PlanItemApplier applier = resolveApplier(item.getCategory());
                applier.apply(item);
                if (item.getAction() != Action.NOOP) {
                    stateService.applyChange(index, item);
                }
            } catch (MissingApplierException e) {
                log.error("No applier for {}: {}", item.getCategory(), e.getMessage());
            } catch (Exception e) {
                log.error("Failed to apply item {}: {}", item.getKey(), e.getMessage(), e);
            }
        }
        stateService.persist(state, index);
    }

    private MasterPlan readMasterPlan() {
        try {
            return planReader.read();
        } catch (Exception e) {
            throw new PlanApplyException("Unable to read master plan", e);
        }
    }

    private PlanItemApplier resolveApplier(FileCategory category) {
        PlanItemApplier applier = appliers.get(category);
        if (applier == null) {
            throw new MissingApplierException("No applier registered for " + category);
        }
        return applier;
    }
}
