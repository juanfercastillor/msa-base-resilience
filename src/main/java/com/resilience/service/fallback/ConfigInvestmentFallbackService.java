package com.resilience.service.fallback;

import com.resilience.service.ResiliencePattern;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import com.resilience.client.RemoteServiceClient;
import com.resilience.config.InvestmentFallbackProperties;
import com.resilience.logging.ResilienceLogger;
import com.resilience.domain.investment.Investment;

/**
 * Fallback implementation using Spring Retry's declarative support.
 * <p>
 * The remote call is retried for transient failures. When all attempts are exhausted,
 * the matching {@code @Recover} method returns a predefined investment table loaded from
 * {@code application.yml} via {@link InvestmentFallbackProperties}.
 */
@Service
public class ConfigInvestmentFallbackService implements ResiliencePattern {

    private static final String PATTERN_ID = "fallback-config-spring";

    private final ResilienceLogger logger = ResilienceLogger.get(ConfigInvestmentFallbackService.class);
    private final RemoteServiceClient remoteServiceClient;
    private final InvestmentFallbackProperties fallbackProperties;

    public ConfigInvestmentFallbackService(@Qualifier("remoteServiceClient") RemoteServiceClient remoteServiceClient,
                                            InvestmentFallbackProperties fallbackProperties) {
        this.remoteServiceClient = remoteServiceClient;
        this.fallbackProperties = fallbackProperties;
    }

    @Override
    @Retryable(
            retryFor = { ResourceAccessException.class, HttpServerErrorException.class, HttpClientErrorException.TooManyRequests.class },
            noRetryFor = HttpClientErrorException.class,
            maxAttemptsExpression = "${remote.service.retry.max-attempts:3}",
            backoff = @Backoff(delayExpression = "${remote.service.retry.backoff-millis:500}"),
            listeners = "remoteServiceRetryListener"
    )
    public String execute() {
        List<Investment> investments = remoteServiceClient.callInvestments();
        return "REMOTE_OK|" + toJson(investments);
    }

    @Recover
    public String recover(Exception e) {
        logger.warn("Retry exhausted for pattern " + PATTERN_ID + ", returning configured fallback investments", e);
        return "FALLBACK_CONFIG|" + toJson(fallbackProperties.getInvestments());
    }

    private String toJson(List<Investment> investments) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < investments.size(); i++) {
            Investment inv = investments.get(i);
            if (i > 0) {
                sb.append(",");
            }
            sb.append("{\"period\":").append(inv.period())
              .append(",\"amount\":").append(inv.amount())
              .append(",\"rate\":").append(inv.rate()).append("}");
        }
        return sb.append("]").toString();
    }
}
