package com.resilience.service.retry;

import com.resilience.service.ResiliencePattern;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import com.resilience.client.RemoteServiceClient;
import com.resilience.exception.RetryExhaustedException;
import com.resilience.logging.ResilienceLogger;

@Service
public class RetryExponentialBackoffService implements ResiliencePattern {

    private static final String PATTERN_ID = "retry-exponential";

    private final ResilienceLogger logger = ResilienceLogger.get(RetryExponentialBackoffService.class);
    private final RemoteServiceClient exponentialBackoffRemoteServiceClient;

    public RetryExponentialBackoffService(
            @Qualifier("exponentialBackoffRemoteServiceClient") RemoteServiceClient exponentialBackoffRemoteServiceClient) {
        this.exponentialBackoffRemoteServiceClient = exponentialBackoffRemoteServiceClient;
    }

    @Override
    public String execute() {
        try {
            exponentialBackoffRemoteServiceClient.callFlaky(30);
            return "READY";
        } catch (HttpClientErrorException e) {
            logger.error("Remote service rejected the request with a non-retryable client error " + e.getStatusCode());
            throw new RetryExhaustedException(PATTERN_ID, "Remote service returned non-retryable client error " + e.getStatusCode(), e);
        } catch (Exception e) {
            logger.error("Retry exhausted for pattern " + PATTERN_ID);
            throw new RetryExhaustedException(PATTERN_ID, "Remote service call failed after all retry attempts", e);
        }
    }
}
