package com.resilience.service.retry;

import com.resilience.service.ResiliencePattern;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import com.resilience.client.RemoteServiceClient;
import com.resilience.exception.RetryExhaustedException;
import com.resilience.logging.ResilienceLogger;

@Service
public class RetryJitterBackoffService implements ResiliencePattern {

    private static final String PATTERN_ID = "retry-jitter";

    private final ResilienceLogger logger = ResilienceLogger.get(RetryJitterBackoffService.class);
    private final RemoteServiceClient exponentialJitterBackoffRemoteServiceClient;

    public RetryJitterBackoffService(
            @Qualifier("exponentialJitterBackoffRemoteServiceClient") RemoteServiceClient exponentialJitterBackoffRemoteServiceClient) {
        this.exponentialJitterBackoffRemoteServiceClient = exponentialJitterBackoffRemoteServiceClient;
    }

    @Override
    public String execute() {
        try {
            exponentialJitterBackoffRemoteServiceClient.callFlaky(30);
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
