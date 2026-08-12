package com.resilience.service.retry;

import com.resilience.service.ResiliencePattern;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

import com.resilience.client.RemoteServiceClient;
import com.resilience.exception.RetryExhaustedException;
import com.resilience.logging.ResilienceLogger;

@Service
public class RetryService implements ResiliencePattern {

    private static final String PATTERN_ID = "retry";

    private final ResilienceLogger logger = ResilienceLogger.get(RetryService.class);
    private final RemoteServiceClient retryingRemoteServiceClient;

    public RetryService(@Qualifier("retryingRemoteServiceClient") RemoteServiceClient retryingRemoteServiceClient) {
        this.retryingRemoteServiceClient = retryingRemoteServiceClient;
    }
    
    @Override
    public String execute() {
        try {
            retryingRemoteServiceClient.callFlaky(30);
            return "READY";
        } catch (HttpClientErrorException e) {
            // Non-retryable client error (e.g. 404, 400): the remote client fails fast without retrying,
            // since retrying the same request would just return the same deterministic error.
            logger.error("Remote service rejected the request with a non-retryable client error " + e.getStatusCode());
            throw new RetryExhaustedException(PATTERN_ID, "Remote service returned non-retryable client error " + e.getStatusCode(), e);
        } catch (Exception e) {
            logger.error("Retry exhausted for pattern retry");
            throw new RetryExhaustedException(PATTERN_ID, "Remote service call failed after all retry attempts", e);
        }
    }
}
