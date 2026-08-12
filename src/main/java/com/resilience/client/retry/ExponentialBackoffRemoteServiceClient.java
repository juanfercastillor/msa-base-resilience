package com.resilience.client.retry;

import com.resilience.client.RemoteServiceClient;

import java.util.List;

import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import com.resilience.domain.investment.Investment;

/**
 * Exponential backoff example: each retry waits longer than the previous one
 * (delay = initialInterval * multiplier ^ attempt), capped at maxInterval. This gives a struggling
 * remote service progressively more time to recover, instead of hammering it at a fixed interval.
 */
public class ExponentialBackoffRemoteServiceClient implements RemoteServiceClient {

    private final RemoteServiceClient delegate;

    public ExponentialBackoffRemoteServiceClient(RemoteServiceClient delegate) {
        this.delegate = delegate;
    }

    @Override
    @Retryable(
            retryFor = { ResourceAccessException.class, HttpServerErrorException.class, HttpClientErrorException.TooManyRequests.class },
            noRetryFor = HttpClientErrorException.class,
            maxAttemptsExpression = "${remote.service.retry.exponential.max-attempts:3}",
            backoff = @Backoff(
                    delayExpression = "${remote.service.retry.exponential.initial-interval-millis:500}",
                    multiplierExpression = "${remote.service.retry.exponential.multiplier:2.0}",
                    maxDelayExpression = "${remote.service.retry.exponential.max-interval-millis:5000}"
            ),
            listeners = "remoteServiceRetryListener"
    )
    public String callDelay(long delayMs) {
        return delegate.callDelay(delayMs);
    }

    @Override
    @Retryable(
            retryFor = { ResourceAccessException.class, HttpServerErrorException.class, HttpClientErrorException.TooManyRequests.class },
            noRetryFor = HttpClientErrorException.class,
            maxAttemptsExpression = "${remote.service.retry.exponential.max-attempts:3}",
            backoff = @Backoff(
                    delayExpression = "${remote.service.retry.exponential.initial-interval-millis:500}",
                    multiplierExpression = "${remote.service.retry.exponential.multiplier:2.0}",
                    maxDelayExpression = "${remote.service.retry.exponential.max-interval-millis:5000}"
            ),
            listeners = "remoteServiceRetryListener"
    )
    public String callFlaky(int failureProbability) {
        return delegate.callFlaky(failureProbability);
    }

    @Override
    public List<Investment> callInvestments() {
        return delegate.callInvestments();
    }
}
