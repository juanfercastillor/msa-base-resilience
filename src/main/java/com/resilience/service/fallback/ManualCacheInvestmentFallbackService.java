package com.resilience.service.fallback;

import com.resilience.service.ResiliencePattern;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.resilience.client.RemoteServiceClient;
import com.resilience.logging.ResilienceLogger;
import com.resilience.domain.investment.Investment;

/**
 * Manual fallback implementation without using any specialized resilience or caching library.
 * <p>
 * The last successful response from the remote service is kept in an in-memory field. If the
 * remote call fails, the cached value is returned. If no cached value exists yet, a hardcoded
 * default table is returned so the consumer always receives a usable response.
 */
@Service
public class ManualCacheInvestmentFallbackService implements ResiliencePattern {

    private static final String PATTERN_ID = "fallback-cache-manual";

    private final ResilienceLogger logger = ResilienceLogger.get(ManualCacheInvestmentFallbackService.class);
    private final RemoteServiceClient remoteServiceClient;

    private volatile List<Investment> cachedInvestments;

    public ManualCacheInvestmentFallbackService(@Qualifier("remoteServiceClient") RemoteServiceClient remoteServiceClient) {
        this.remoteServiceClient = remoteServiceClient;
    }

    @Override
    public String execute() {
        try {
            List<Investment> investments = remoteServiceClient.callInvestments();
            this.cachedInvestments = List.copyOf(investments);
            return "REMOTE_OK|" + toJson(investments);
        } catch (Exception e) {
            logger.warn("Remote investment service failed for pattern " + PATTERN_ID + ", returning cached/default fallback", e);
            List<Investment> fallback = cachedInvestments != null ? cachedInvestments : defaultInvestments();
            return "FALLBACK_CACHE|" + toJson(fallback);
        }
    }

    private List<Investment> defaultInvestments() {
        return List.of(
                new Investment(1, 1000.0, 0.05),
                new Investment(3, 3000.0, 0.075),
                new Investment(6, 6000.0, 0.10),
                new Investment(12, 12000.0, 0.125),
                new Investment(24, 24000.0, 0.15)
        );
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
