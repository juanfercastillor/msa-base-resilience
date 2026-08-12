package com.resilience.exception;

public class ServiceTimeoutException extends RuntimeException {

    private final String patternId;

    public ServiceTimeoutException(String patternId, String message, Throwable cause) {
        super(message, cause);
        this.patternId = patternId;
    }

    public String getPatternId() {
        return patternId;
    }
}
