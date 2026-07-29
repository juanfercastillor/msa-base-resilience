package com.resilience.service;

import org.springframework.stereotype.Service;

import com.resilience.logging.ResilienceLogger;
import com.resilience.model.PatternRequest;
import com.resilience.model.PatternResponse;

@Service
public class ResilienceService {

    private final ResilienceLogger logger = ResilienceLogger.get(ResilienceService.class);

    public PatternResponse executePattern(PatternRequest pattern) {

        String patternId = pattern.id();
        logger.info(pattern);
        if (patternId == null || patternId.isBlank()) {
            return new PatternResponse(patternId, "INVALID_PATTERN");
        }

        String status = switch (patternId.toLowerCase()) {
            case "circuit-breaker" -> "CLOSED";
            case "retry" -> "READY";
            case "bulkhead" -> "AVAILABLE";
            case "rate-limiter" -> "ALLOWED";
            case "timeout" -> "CONFIGURED";
            case "fallback" -> "FALLBACK_READY";
            default -> "UNKNOWN_PATTERN";
        };

        return new PatternResponse(patternId, status);
    }
}
