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
 * Fixed backoff example: every retry waits the same, constant amount of time. Simple and predictable,
 * but it neither gives a struggling remote service more time to recover on later attempts, nor spreads
 * out retries from multiple callers that failed at the same time.
 * <p>
 * See {@link ExponentialBackoffRemoteServiceClient} and {@link ExponentialJitterBackoffRemoteServiceClient}
 * for alternative backoff strategies.
 * <p>
 * Only transient failures are worth retrying:
 * <ul>
 *   <li>{@link ResourceAccessException} - connection/read timeouts, connection refused, DNS issues, etc.</li>
 *   <li>{@link HttpServerErrorException} - 5xx responses, which usually indicate a transient problem on the remote side.</li>
 *   <li>{@link HttpClientErrorException.TooManyRequests} - 429, where the caller is explicitly told to back off and retry.</li>
 * </ul>
 * Any other 4xx ({@link HttpClientErrorException}, e.g. 400/401/403/404/409) is a deterministic client error:
 * the same request would fail again, so retrying it would just waste time and load on the remote service.
 */
public class RetryingRemoteServiceClient implements RemoteServiceClient {

    private final RemoteServiceClient delegate;

    public RetryingRemoteServiceClient(RemoteServiceClient delegate) {
        this.delegate = delegate;
    }

    @Override
    @Retryable(
            retryFor = { ResourceAccessException.class, HttpServerErrorException.class, HttpClientErrorException.TooManyRequests.class },
            noRetryFor = HttpClientErrorException.class,
            maxAttemptsExpression = "${remote.service.retry.max-attempts:3}",
            backoff = @Backoff(delayExpression = "${remote.service.retry.backoff-millis:500}"),
            listeners = "remoteServiceRetryListener"
    )
    public String callDelay(long delayMs) {
        return delegate.callDelay(delayMs);
    }

    @Override
    @Retryable(
            retryFor = { ResourceAccessException.class, HttpServerErrorException.class, HttpClientErrorException.TooManyRequests.class },
            noRetryFor = HttpClientErrorException.class,
            maxAttemptsExpression = "${remote.service.retry.max-attempts:3}",
            backoff = @Backoff(delayExpression = "${remote.service.retry.backoff-millis:500}"),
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
