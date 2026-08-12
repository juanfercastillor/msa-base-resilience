package com.resilience;


import com.intuit.karate.Results;
import com.intuit.karate.Runner;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResilienceApiTest {

    @Test
    void testResilienceApi() {
        Results results = Runner.path("classpath:com/resilience/features")
                .relativeTo(getClass())
                .parallel(1);
        assertEquals(0, results.getFailCount(), results.getErrorMessages());
    }
}
