package com.example.cacskeleton.service;

import com.example.cacskeleton.model.*;
import com.example.cacskeleton.repository.StateRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;

@Service
public class StateService {

    private final StateRepository stateRepository;

    public StateService(StateRepository stateRepository) {
        this.stateRepository = stateRepository;
    }

    public StateSnapshot loadState() {
        return stateRepository.load();
    }

    public void applyChange(Map<ResourceKey, ResourceSpec> index, PlanItem item) {
        if (item.getAction() == Action.DELETE) {
            index.remove(new ResourceKey(item.getCategory(), item.getScope(), item.getId()));
            return;
        }
        index.put(new ResourceKey(item.getCategory(), item.getScope(), item.getId()), item.getAfter());
    }

    public void persist(StateSnapshot current, Map<ResourceKey, ResourceSpec> index) {
        StateSnapshot snapshot = new StateSnapshot();
        snapshot.setMetadata(current.getMetadata());
        snapshot.replaceFromMap(index);
        StateMetadata metadata = snapshot.getMetadata();
        metadata.setVersion(metadata.getVersion() + 1);
        metadata.setUpdatedAt(Instant.now());
        stateRepository.save(snapshot);
    }
}
