package com.resilience.exception;

public class RetryExhaustedException extends RuntimeException {

    private final String patternId;

    public RetryExhaustedException(String patternId, String message, Throwable cause) {
        super(message, cause);
        this.patternId = patternId;
    }

    public String getPatternId() {
        return patternId;
    }
}
