package com.example.cacskeleton.repository;

import com.example.cacskeleton.model.StateSnapshot;

public interface StateRepository {
    StateSnapshot load();

    void save(StateSnapshot snapshot);
}
