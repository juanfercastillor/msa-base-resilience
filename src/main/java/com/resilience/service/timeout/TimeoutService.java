package com.resilience.service.timeout;

import com.resilience.service.ResiliencePattern;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

import com.resilience.client.RemoteServiceClient;
import com.resilience.exception.ServiceTimeoutException;
import com.resilience.logging.ResilienceLogger;

@Service
public class TimeoutService implements ResiliencePattern {

    private static final String PATTERN_ID = "timeout";

    private final ResilienceLogger logger = ResilienceLogger.get(TimeoutService.class);
    private final RemoteServiceClient remoteServiceClient;

    public TimeoutService(@Qualifier("remoteServiceClient") RemoteServiceClient remoteServiceClient) {
        this.remoteServiceClient = remoteServiceClient;
    }

    @Override
    public String execute() {
        long delayMs = 500 + (long) (Math.random() * 5500);
        logger.info("Calling remote delay endpoint with delayMs=" + delayMs);
        try {
            remoteServiceClient.callDelay(delayMs);
            logger.info("Remote call completed for pattern timeout with delayMs=" + delayMs + " has been completed");
            return "COMPLETED";
        } catch (ResourceAccessException e) {
            logger.error("Timeout occurred for pattern timeout with delayMs=" + delayMs);
            throw new ServiceTimeoutException(PATTERN_ID, "Remote service did not respond in time", e);
        }
    }
}
