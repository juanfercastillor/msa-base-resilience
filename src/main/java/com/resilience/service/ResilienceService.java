package com.resilience.service;

import com.resilience.service.retry.RetryService;
import com.resilience.service.retry.RetryExponentialBackoffService;
import com.resilience.service.retry.RetryJitterBackoffService;
import com.resilience.service.timeout.TimeoutService;
import com.resilience.service.fallback.ManualCacheInvestmentFallbackService;
import com.resilience.service.fallback.ConfigInvestmentFallbackService;

import org.springframework.stereotype.Service;

import com.resilience.logging.ResilienceLogger;
import com.resilience.api.request.PatternRequest;
import com.resilience.api.response.PatternResponse;

@Service
public class ResilienceService {

    private final ResilienceLogger logger = ResilienceLogger.get(ResilienceService.class);
    private final RetryService retryservice;
    private final RetryExponentialBackoffService retryExponentialBackoffService;
    private final RetryJitterBackoffService retryJitterBackoffService;
    private final TimeoutService timeoutService;
    private final ManualCacheInvestmentFallbackService manualCacheInvestmentFallbackService;
    private final ConfigInvestmentFallbackService configInvestmentFallbackService;

    public ResilienceService(RetryService retryservice,
                              RetryExponentialBackoffService retryExponentialBackoffService,
                              RetryJitterBackoffService retryJitterBackoffService,
                              TimeoutService timeoutService,
                              ManualCacheInvestmentFallbackService manualCacheInvestmentFallbackService,
                              ConfigInvestmentFallbackService configInvestmentFallbackService) {
        this.retryservice = retryservice;
        this.retryExponentialBackoffService = retryExponentialBackoffService;
        this.retryJitterBackoffService = retryJitterBackoffService;
        this.timeoutService = timeoutService;
        this.manualCacheInvestmentFallbackService = manualCacheInvestmentFallbackService;
        this.configInvestmentFallbackService = configInvestmentFallbackService;
    }

    public PatternResponse executePattern(PatternRequest pattern) {

        String patternId = pattern.id();
        logger.info(pattern);
        if (patternId == null || patternId.isBlank()) {
            return new PatternResponse(patternId, "INVALID_PATTERN");
        }

        String status = switch (patternId.toLowerCase()) {
            case "circuit-breaker" -> "CLOSED";
            case "retry" -> this.retryservice.execute();
            case "retry-exponential" -> this.retryExponentialBackoffService.execute();
            case "retry-jitter" -> this.retryJitterBackoffService.execute();
            case "bulkhead" -> "AVAILABLE";
            case "rate-limiter" -> "ALLOWED";
            case "timeout" -> this.timeoutService.execute();
            case "fallback" -> "FALLBACK_READY";
            case "fallback-cache-manual" -> this.manualCacheInvestmentFallbackService.execute();
            case "fallback-config-spring" -> this.configInvestmentFallbackService.execute();
            default -> "UNKNOWN_PATTERN";
        };

        return new PatternResponse(patternId, status);
    }
}
