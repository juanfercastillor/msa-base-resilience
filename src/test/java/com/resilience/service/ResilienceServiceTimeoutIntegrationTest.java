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
import com.resilience.exception.ServiceTimeoutException;
import com.resilience.api.request.PatternRequest;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(classes = {ResilienceService.class, RetryService.class, RetryExponentialBackoffService.class, RetryJitterBackoffService.class, TimeoutService.class, ManualCacheInvestmentFallbackService.class, ConfigInvestmentFallbackService.class, RemoteServiceConfig.class, RemoteServiceRetryListener.class}, webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ResilienceServiceTimeoutIntegrationTest {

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
    }

    @Autowired
    private ResilienceService resilienceService;

    @Test
    void timeoutPattern_throwsServiceTimeoutException_whenRemoteServiceExceedsReadTimeout() {
        stubFor(get(urlMatching("/delay/\\d+"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withFixedDelay(3000)
                        .withBody("{\"delayMs\":5000,\"status\":\"DELAYED_OK\"}")));

        ServiceTimeoutException exception = assertThrows(ServiceTimeoutException.class,
                () -> resilienceService.executePattern(new PatternRequest("timeout")));

        assertEquals("timeout", exception.getPatternId());
    }
}
