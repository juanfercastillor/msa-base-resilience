package com.resilience.client.listener;

import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.retry.RetryListener;
import org.springframework.stereotype.Component;

import com.resilience.logging.ResilienceLogger;

@Component("remoteServiceRetryListener")
public class RemoteServiceRetryListener implements RetryListener {

    private final ResilienceLogger logger = ResilienceLogger.get(RemoteServiceRetryListener.class);

    @Override
    public <T, E extends Throwable> void onError(RetryContext context, RetryCallback<T, E> callback, Throwable throwable) {
        logger.error("Remote call failed on attempt " + context.getRetryCount() + ": " + throwable.getMessage());
    }
}
