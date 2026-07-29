package com.resilience.service;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

import com.resilience.model.PatternRequest;
import com.resilience.model.PatternResponse;

class ResilienceServiceTest {

    private final ResilienceService service = new ResilienceService();

    @Test
    void shouldReturnStatusForKnownPatterns() {
        assertThat(service.executePattern(new PatternRequest("circuit-breaker")).status()).isEqualTo("CLOSED");
        assertThat(service.executePattern(new PatternRequest("retry")).status()).isEqualTo("READY");
        assertThat(service.executePattern(new PatternRequest("bulkhead")).status()).isEqualTo("AVAILABLE");
        assertThat(service.executePattern(new PatternRequest("rate-limiter")).status()).isEqualTo("ALLOWED");
        assertThat(service.executePattern(new PatternRequest("timeout")).status()).isEqualTo("CONFIGURED");
        assertThat(service.executePattern(new PatternRequest("fallback")).status()).isEqualTo("FALLBACK_READY");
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
