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
 * Exponential backoff with jitter example: same growth as plain exponential backoff, but each
 * computed delay is additionally randomized (uniformly between half of it and itself). This avoids
 * multiple client instances that failed at the same time from retrying in lockstep and causing a new
 * synchronized spike of load against the remote service (the "thundering herd" problem).
 */
public class ExponentialJitterBackoffRemoteServiceClient implements RemoteServiceClient {

    private final RemoteServiceClient delegate;

    public ExponentialJitterBackoffRemoteServiceClient(RemoteServiceClient delegate) {
        this.delegate = delegate;
    }

    @Override
    @Retryable(
            retryFor = { ResourceAccessException.class, HttpServerErrorException.class, HttpClientErrorException.TooManyRequests.class },
            noRetryFor = HttpClientErrorException.class,
            maxAttemptsExpression = "${remote.service.retry.exponential-jitter.max-attempts:3}",
            backoff = @Backoff(
                    delayExpression = "${remote.service.retry.exponential-jitter.initial-interval-millis:500}",
                    multiplierExpression = "${remote.service.retry.exponential-jitter.multiplier:2.0}",
                    maxDelayExpression = "${remote.service.retry.exponential-jitter.max-interval-millis:5000}",
                    random = true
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
            maxAttemptsExpression = "${remote.service.retry.exponential-jitter.max-attempts:3}",
            backoff = @Backoff(
                    delayExpression = "${remote.service.retry.exponential-jitter.initial-interval-millis:500}",
                    multiplierExpression = "${remote.service.retry.exponential-jitter.multiplier:2.0}",
                    maxDelayExpression = "${remote.service.retry.exponential-jitter.max-interval-millis:5000}",
                    random = true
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
