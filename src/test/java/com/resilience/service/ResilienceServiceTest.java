package com.resilience.service;

import com.resilience.service.retry.RetryService;
import com.resilience.service.retry.RetryExponentialBackoffService;
import com.resilience.service.retry.RetryJitterBackoffService;
import com.resilience.service.timeout.TimeoutService;
import com.resilience.service.fallback.ManualCacheInvestmentFallbackService;
import com.resilience.service.fallback.ConfigInvestmentFallbackService;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

import com.resilience.client.RemoteServiceClient;
import com.resilience.config.InvestmentFallbackProperties;
import com.resilience.domain.investment.Investment;
import com.resilience.api.request.PatternRequest;
import com.resilience.api.response.PatternResponse;

import java.util.List;

class ResilienceServiceTest {

    private final RemoteServiceClient remoteServiceClient = new RemoteServiceClient() {
        @Override
        public String callDelay(long delayMs) {
            return "mocked";
        }

        @Override
        public String callFlaky(int failureProbability) {
            return "mocked";
        }

        @Override
        public List<Investment> callInvestments() {
            return List.of(new Investment(1, 1000.0, 0.05));
        }
    };
    private final InvestmentFallbackProperties fallbackProperties = new InvestmentFallbackProperties();
    private final RetryService retryService = new RetryService(remoteServiceClient);
    private final RetryExponentialBackoffService retryExponentialBackoffService = new RetryExponentialBackoffService(remoteServiceClient);
    private final RetryJitterBackoffService retryJitterBackoffService = new RetryJitterBackoffService(remoteServiceClient);
    private final TimeoutService timeoutService = new TimeoutService(remoteServiceClient);
    private final ManualCacheInvestmentFallbackService manualCacheInvestmentFallbackService = new ManualCacheInvestmentFallbackService(remoteServiceClient);
    private final ConfigInvestmentFallbackService configInvestmentFallbackService = new ConfigInvestmentFallbackService(remoteServiceClient, fallbackProperties);
    private final ResilienceService service = new ResilienceService(
            retryService, retryExponentialBackoffService, retryJitterBackoffService, timeoutService,
            manualCacheInvestmentFallbackService, configInvestmentFallbackService);

    @Test
    void shouldReturnStatusForKnownPatterns() {
        assertThat(service.executePattern(new PatternRequest("circuit-breaker")).status()).isEqualTo("CLOSED");
        assertThat(service.executePattern(new PatternRequest("retry")).status()).isEqualTo("READY");
        assertThat(service.executePattern(new PatternRequest("retry-exponential")).status()).isEqualTo("READY");
        assertThat(service.executePattern(new PatternRequest("retry-jitter")).status()).isEqualTo("READY");
        assertThat(service.executePattern(new PatternRequest("bulkhead")).status()).isEqualTo("AVAILABLE");
        assertThat(service.executePattern(new PatternRequest("rate-limiter")).status()).isEqualTo("ALLOWED");
        assertThat(service.executePattern(new PatternRequest("timeout")).status()).isEqualTo("COMPLETED");
        assertThat(service.executePattern(new PatternRequest("fallback")).status()).isEqualTo("FALLBACK_READY");
        assertThat(service.executePattern(new PatternRequest("fallback-cache-manual")).status()).startsWith("REMOTE_OK|");
        assertThat(service.executePattern(new PatternRequest("fallback-config-spring")).status()).startsWith("REMOTE_OK|");
    }

    @Test
    void shouldReturnUnknownPatternStatusForUnrecognizedId() {
        PatternResponse response = service.executePattern(new PatternRequest("not-a-pattern"));

        assertThat(response.patternId()).isEqualTo("not-a-pattern");
        assertThat(response.status()).isEqualTo("UNKNOWN_PATTERN");
    }

    @Test
    void shouldReturnInvalidPatternStatusForBlankOrNullId() {
        assertThat(service.executePattern(new PatternRequest(" ")).status()).isEqualTo("INVALID_PATTERN");
        assertThat(service.executePattern(new PatternRequest(null)).status()).isEqualTo("INVALID_PATTERN");
    }
}
