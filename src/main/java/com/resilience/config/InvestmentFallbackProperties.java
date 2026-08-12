package com.resilience.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import com.resilience.domain.investment.Investment;

@ConfigurationProperties(prefix = "fallback")
public class InvestmentFallbackProperties {

    private List<Investment> investments = new ArrayList<>();

    public List<Investment> getInvestments() {
        return investments;
    }

    public void setInvestments(List<Investment> investments) {
        this.investments = investments;
    }
}
