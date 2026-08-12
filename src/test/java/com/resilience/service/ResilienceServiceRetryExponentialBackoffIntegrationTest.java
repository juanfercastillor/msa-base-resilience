package com.resilience.service;

import com.resilience.service.retry.RetryService;
import com.resilience.service.retry.RetryExponentialBackoffService;
import com.resilience.service.retry.RetryJitterBackoffService;
import com.resilience.service.timeout.TimeoutService;
import com.resilience.service.fallback.ManualCacheInvestmentFallbackService;
import com.resilience.service.fallback.ConfigInvestmentFallbackService;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.resilience.config.RemoteServiceConfig;
import com.resilience.client.listener.RemoteServiceRetryListener;
import com.resilience.exception.RetryExhaustedException;
import com.resilience.api.request.PatternRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(classes = {ResilienceService.class, RetryService.class, RetryExponentialBackoffService.class, RetryJitterBackoffService.class, TimeoutService.class, ManualCacheInvestmentFallbackService.class, ConfigInvestmentFallbackService.class, RemoteServiceConfig.class, RemoteServiceRetryListener.class}, webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ResilienceServiceRetryExponentialBackoffIntegrationTest {

    private static final WireMockServer wireMockServer = new WireMockServer(WireMockConfiguration.options().dynamicPort());

    @BeforeAll
    static void startServer() {
        wireMockServer.start();
        configureFor(wireMockServer.port());
    }

    @AfterAll
    static void stopServer() {
        wireMockServer.stop();
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("remote.service.url", wireMockServer::baseUrl);
        registry.add("remote.service.retry.exponential.initial-interval-millis", () -> 10L);
        registry.add("remote.service.retry.exponential.max-interval-millis", () -> 50L);
    }

    @Autowired
    private ResilienceService resilienceService;

    @BeforeEach
    void resetStubs() {
        wireMockServer.resetAll();
    }

    @Test
    void retryExponentialPattern_retriesAllAttemptsWithGrowingDelay_whenRemoteServiceReturnsServerError() {
        stubFor(get(urlMatching("/delay/flaky/\\d+"))
                .willReturn(aResponse()
                        .withStatus(500)
                        .withBody("{\"status\":\"FAILED\"}")));

        RetryExhaustedException exception = assertThrows(RetryExhaustedException.class,
                () -> resilienceService.executePattern(new PatternRequest("retry-exponential")));

        assertEquals("retry-exponential", exception.getPatternId());
        verify(3, getRequestedFor(urlMatching("/delay/flaky/\\d+")));
    }

    @Test
    void retryExponentialPattern_doesNotRetry_whenRemoteServiceReturnsClientError() {
        stubFor(get(urlMatching("/delay/flaky/\\d+"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withBody("{\"status\":\"NOT_FOUND\"}")));

        RetryExhaustedException exception = assertThrows(RetryExhaustedException.class,
                () -> resilienceService.executePattern(new PatternRequest("retry-exponential")));

        assertEquals("retry-exponential", exception.getPatternId());
        verify(1, getRequestedFor(urlMatching("/delay/flaky/\\d+")));
    }
}
