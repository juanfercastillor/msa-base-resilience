package com.resilience.config;

import com.resilience.client.retry.RetryingRemoteServiceClient;
import com.resilience.client.retry.ExponentialBackoffRemoteServiceClient;
import com.resilience.client.retry.ExponentialJitterBackoffRemoteServiceClient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.web.client.RestClient;

import com.resilience.client.RemoteServiceClient;
import com.resilience.client.RestClientRemoteServiceClient;

import java.time.Duration;

@Configuration
@EnableRetry(proxyTargetClass = true)
@EnableConfigurationProperties(InvestmentFallbackProperties.class)
public class RemoteServiceConfig {

    @Bean
    public RemoteServiceClient remoteServiceClient(
            @Value("${remote.service.url}") String baseUrl,
            @Value("${remote.service.connect-timeout:2s}") Duration connectTimeout,
            @Value("${remote.service.read-timeout:2s}") Duration readTimeout) {

        return createClient(baseUrl, connectTimeout, readTimeout);
    }

    @Bean
    public RemoteServiceClient retryingRemoteServiceClient(
            @Value("${remote.service.url}") String baseUrl,
            @Value("${remote.service.connect-timeout:2s}") Duration connectTimeout,
            @Value("${remote.service.read-timeout:2s}") Duration readTimeout) {

        RemoteServiceClient delegate = createClient(baseUrl, connectTimeout, readTimeout);
        return new RetryingRemoteServiceClient(delegate);
    }

    @Bean
    public RemoteServiceClient exponentialBackoffRemoteServiceClient(
            @Value("${remote.service.url}") String baseUrl,
            @Value("${remote.service.connect-timeout:2s}") Duration connectTimeout,
            @Value("${remote.service.read-timeout:2s}") Duration readTimeout) {

        RemoteServiceClient delegate = createClient(baseUrl, connectTimeout, readTimeout);
        return new ExponentialBackoffRemoteServiceClient(delegate);
    }

    @Bean
    public RemoteServiceClient exponentialJitterBackoffRemoteServiceClient(
            @Value("${remote.service.url}") String baseUrl,
            @Value("${remote.service.connect-timeout:2s}") Duration connectTimeout,
            @Value("${remote.service.read-timeout:2s}") Duration readTimeout) {

        RemoteServiceClient delegate = createClient(baseUrl, connectTimeout, readTimeout);
        return new ExponentialJitterBackoffRemoteServiceClient(delegate);
    }

    private RemoteServiceClient createClient(String baseUrl, Duration connectTimeout, Duration readTimeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);

        RestClient restClient = RestClient.builder()
                .requestFactory(factory)
                .baseUrl(baseUrl)
                .build();

        return new RestClientRemoteServiceClient(restClient);
    }
}
