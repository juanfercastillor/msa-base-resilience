package com.resilience.client;

import java.util.List;

import com.resilience.domain.investment.Investment;

public interface RemoteServiceClient {

    String callDelay(long delayMs);

    String callFlaky(int failureProbability);

    List<Investment> callInvestments();
}
