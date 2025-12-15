package com.example.cacskeleton.exception;

public class PlanApplyException extends RuntimeException {
    public PlanApplyException(String message) {
        super(message);
    }

    public PlanApplyException(String message, Throwable cause) {
        super(message, cause);
    }
}
