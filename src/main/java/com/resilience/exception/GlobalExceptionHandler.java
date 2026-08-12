package com.resilience.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.resilience.api.response.PatternResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ServiceTimeoutException.class)
    public ResponseEntity<PatternResponse> handleServiceTimeout(ServiceTimeoutException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new PatternResponse(ex.getPatternId(), "TIMEOUT"));
    }

    @ExceptionHandler(RetryExhaustedException.class)
    public ResponseEntity<PatternResponse> handleRetryExhausted(RetryExhaustedException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new PatternResponse(ex.getPatternId(), "RETRY_EXHAUSTED"));
    }
}
