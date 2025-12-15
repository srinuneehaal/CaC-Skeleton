package com.example.cacskeleton.exception;

public class PlanBuildException extends RuntimeException {
    public PlanBuildException(String message) {
        super(message);
    }

    public PlanBuildException(String message, Throwable cause) {
        super(message, cause);
    }
}
