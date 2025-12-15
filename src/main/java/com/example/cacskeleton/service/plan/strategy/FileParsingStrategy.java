package com.example.cacskeleton.service.plan.strategy;

import com.example.cacskeleton.model.LoadedFile;

import java.nio.file.Path;

public interface FileParsingStrategy {
    boolean supports(Path path);

    LoadedFile parse(Path path);
}
