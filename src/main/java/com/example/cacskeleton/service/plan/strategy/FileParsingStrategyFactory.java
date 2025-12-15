package com.example.cacskeleton.service.plan.strategy;

import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.List;

@Component
public class FileParsingStrategyFactory {

    private final List<FileParsingStrategy> strategies;

    public FileParsingStrategyFactory(List<FileParsingStrategy> strategies) {
        this.strategies = strategies;
    }

    public FileParsingStrategy resolve(Path path) {
        return strategies.stream()
                .filter(strategy -> strategy.supports(path))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No parsing strategy for " + path));
    }
}
