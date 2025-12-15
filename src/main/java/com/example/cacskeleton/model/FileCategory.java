package com.example.cacskeleton.model;

import java.util.Locale;

public enum FileCategory {
    SERVICE,
    DATABASE,
    QUEUE,
    GENERIC;

    public static FileCategory fromDirectory(String directoryName) {
        if (directoryName == null) {
            return GENERIC;
        }
        String normalized = directoryName.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "services", "service" -> SERVICE;
            case "databases", "database", "db" -> DATABASE;
            case "queues", "queue" -> QUEUE;
            default -> GENERIC;
        };
    }
}
