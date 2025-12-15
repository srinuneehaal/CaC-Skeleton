package com.example.cacskeleton.service;

import com.example.cacskeleton.exception.PlanBuildException;
import com.example.cacskeleton.model.*;
import com.example.cacskeleton.service.plan.PlanOrderingRuleEngine;
import com.example.cacskeleton.service.plan.strategy.FileParsingStrategy;
import com.example.cacskeleton.service.plan.strategy.FileParsingStrategyFactory;
import com.example.cacskeleton.util.PayloadComparator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PlanService {

    private static final Logger log = LoggerFactory.getLogger(PlanService.class);
    private final FileParsingStrategyFactory parsingStrategyFactory;
    private final StateService stateService;
    private final PayloadComparator payloadComparator;
    private final PlanOrderingRuleEngine orderingRuleEngine;

    public PlanService(FileParsingStrategyFactory parsingStrategyFactory,
                       StateService stateService,
                       PayloadComparator payloadComparator,
                       PlanOrderingRuleEngine orderingRuleEngine) {
        this.parsingStrategyFactory = parsingStrategyFactory;
        this.stateService = stateService;
        this.payloadComparator = payloadComparator;
        this.orderingRuleEngine = orderingRuleEngine;
    }

    public MasterPlan buildPlan(List<Path> changedPaths) {
        StateSnapshot state = stateService.loadState();
        Map<ResourceKey, ResourceSpec> current = state.asMap();
        Map<ResourceKey, ResourceSpec> desired = new HashMap<>();
        Map<ResourceKey, String> sourceByKey = new HashMap<>();

        if (changedPaths == null || changedPaths.isEmpty()) {
            return emptyPlan(state);
        }

        for (Path path : changedPaths) {
            try {
                loadDesired(path, desired, sourceByKey);
            } catch (Exception e) {
                log.error("Skipping {} due to parse error: {}", path, e.getMessage());
            }
        }

        MasterPlan masterPlan = new MasterPlan();
        masterPlan.getMetadata().setBaseStateVersion(state.getMetadata().getVersion());
        masterPlan.getMetadata().setGeneratedAt(Instant.now());
        masterPlan.getMetadata().setSources(sourceByKey.values().stream().distinct().sorted().toList());

        for (Map.Entry<ResourceKey, ResourceSpec> entry : desired.entrySet()) {
            ResourceKey key = entry.getKey();
            ResourceSpec desiredSpec = entry.getValue();
            ResourceSpec existing = current.get(key);
            if (existing == null) {
                masterPlan.addItem(new PlanItem(Action.CREATE, key.getCategory(), key.getScope(), key.getId(),
                        sourceByKey.get(key), null, desiredSpec));
            } else if (!payloadComparator.equals(existing, desiredSpec)) {
                masterPlan.addItem(new PlanItem(Action.UPDATE, key.getCategory(), key.getScope(), key.getId(),
                        sourceByKey.get(key), existing, desiredSpec));
            }
        }

        if (!desired.isEmpty()) {
            for (Map.Entry<ResourceKey, ResourceSpec> entry : current.entrySet()) {
                if (!desired.containsKey(entry.getKey())) {
                    ResourceKey key = entry.getKey();
                    masterPlan.addItem(new PlanItem(Action.DELETE, key.getCategory(), key.getScope(), key.getId(),
                            "state:" + key, entry.getValue(), null));
                }
            }
        } else {
            log.warn("No desired resources parsed; skipping delete detection to avoid wiping state.");
        }

        return orderingRuleEngine.applyOrdering(masterPlan);
    }

    private void loadDesired(Path path,
                             Map<ResourceKey, ResourceSpec> desired,
                             Map<ResourceKey, String> sourceByKey) {
        FileParsingStrategy strategy = parsingStrategyFactory.resolve(path);
        LoadedFile loadedFile = strategy.parse(path);
        if (loadedFile.getPayload() == null || loadedFile.getPayload().getResources() == null) {
            throw new PlanBuildException("Empty payload for " + path);
        }
        for (ResourceSpec spec : loadedFile.getPayload().getResources()) {
            if (spec == null || spec.getId() == null) {
                continue;
            }
            ResourceKey key = new ResourceKey(loadedFile.getCategory(), loadedFile.getScope(), spec.getId());
            desired.put(key, spec);
            sourceByKey.put(key, path.toString());
        }
    }

    private MasterPlan emptyPlan(StateSnapshot state) {
        MasterPlan plan = new MasterPlan();
        plan.getMetadata().setBaseStateVersion(state.getMetadata().getVersion());
        plan.getMetadata().setGeneratedAt(Instant.now());
        return plan;
    }
}
