package com.resilience.client;

import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.client.RestClient;

import com.resilience.domain.investment.Investment;

public class RestClientRemoteServiceClient implements RemoteServiceClient {

    private static final ParameterizedTypeReference<List<Investment>> INVESTMENT_LIST_TYPE = new ParameterizedTypeReference<>() {};

    private final RestClient restClient;

    public RestClientRemoteServiceClient(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public String callDelay(long delayMs) {
        return restClient.get()
                .uri("/delay/{ms}", delayMs)
                .retrieve()
                .body(String.class);
    }

    @Override
    public String callFlaky(int failureProbability) {
        return restClient.get()
                .uri("/delay/flaky/{failureProbability}", failureProbability)
                .retrieve()
                .body(String.class);
    }

    @Override
    public List<Investment> callInvestments() {
        return restClient.get()
                .uri("/investments")
                .retrieve()
                .body(INVESTMENT_LIST_TYPE);
    }
}
