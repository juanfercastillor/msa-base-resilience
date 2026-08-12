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
class ConfigInvestmentFallbackIntegrationTest {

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
        registry.add("remote.service.retry.backoff-millis", () -> 10L);
    }

    @Autowired
    private ResilienceService resilienceService;

    @BeforeEach
    void resetStubs() {
        wireMockServer.resetAll();
    }

    @Test
    void fallbackConfigSpring_returnsRemoteData_whenRemoteServiceIsHealthy() {
        stubFor(get(urlEqualTo("/investments"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[{\"period\":7,\"amount\":7777.0,\"rate\":0.0777}]")));

        String status = resilienceService.executePattern(new PatternRequest("fallback-config-spring")).status();

        assertThat(status).startsWith("REMOTE_OK|");
        assertThat(status).contains("\"period\":7").contains("\"amount\":7777.0").contains("\"rate\":0.0777");
        verify(1, getRequestedFor(urlEqualTo("/investments")));
    }

    @Test
    void fallbackConfigSpring_returnsConfiguredData_whenRemoteServiceFails() {
        stubFor(get(urlEqualTo("/investments"))
                .willReturn(aResponse().withStatus(500).withBody("{}")));

        String status = resilienceService.executePattern(new PatternRequest("fallback-config-spring")).status();

        assertThat(status).startsWith("FALLBACK_CONFIG|");
        assertThat(status).contains("\"period\":1").contains("\"amount\":1000.0").contains("\"rate\":0.05");
        verify(3, getRequestedFor(urlEqualTo("/investments")));
    }
}
