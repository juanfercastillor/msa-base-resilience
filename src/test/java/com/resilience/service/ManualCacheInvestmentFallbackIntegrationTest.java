package com.resilience.service;

import com.resilience.service.retry.RetryService;
import com.resilience.service.retry.RetryExponentialBackoffService;
import com.resilience.service.retry.RetryJitterBackoffService;
import com.resilience.service.timeout.TimeoutService;
import com.resilience.service.fallback.ManualCacheInvestmentFallbackService;
import com.resilience.service.fallback.ConfigInvestmentFallbackService;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.resilience.config.RemoteServiceConfig;
import com.resilience.client.listener.RemoteServiceRetryListener;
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
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = {ResilienceService.class, RetryService.class, RetryExponentialBackoffService.class, RetryJitterBackoffService.class, TimeoutService.class, ManualCacheInvestmentFallbackService.class, ConfigInvestmentFallbackService.class, RemoteServiceConfig.class, RemoteServiceRetryListener.class}, webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ManualCacheInvestmentFallbackIntegrationTest {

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

    @BeforeEach
    void resetStubs() {
        wireMockServer.resetAll();
    }

    @Test
    void fallbackCacheManual_returnsDefaultData_whenRemoteFailsAndCacheIsEmpty() {
        stubFor(get(urlEqualTo("/investments"))
                .willReturn(aResponse().withStatus(500).withBody("{}")));

        String status = resilienceService.executePattern(new PatternRequest("fallback-cache-manual")).status();

        assertThat(status).startsWith("FALLBACK_CACHE|");
        assertThat(status).contains("\"period\":1").contains("\"amount\":1000.0").contains("\"rate\":0.05");
        verify(1, getRequestedFor(urlEqualTo("/investments")));
    }

    @Test
    void fallbackCacheManual_returnsCachedData_whenRemoteFailsAfterSuccessfulCall() throws Exception {
        String remoteJson = new ObjectMapper().writeValueAsString(
                java.util.List.of(new com.resilience.domain.investment.Investment(99, 99999.0, 0.99)));

        stubFor(get(urlEqualTo("/investments"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(remoteJson)));

        String firstStatus = resilienceService.executePattern(new PatternRequest("fallback-cache-manual")).status();
        assertThat(firstStatus).startsWith("REMOTE_OK|").contains("\"period\":99");

        wireMockServer.resetAll();
        stubFor(get(urlEqualTo("/investments"))
                .willReturn(aResponse().withStatus(500).withBody("{}")));

        String secondStatus = resilienceService.executePattern(new PatternRequest("fallback-cache-manual")).status();
        assertThat(secondStatus).startsWith("FALLBACK_CACHE|").contains("\"period\":99");
        verify(1, getRequestedFor(urlEqualTo("/investments")));
    }
}
