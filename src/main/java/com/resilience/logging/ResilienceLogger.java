package com.resilience.logging;

import org.slf4j.LoggerFactory;

public class ResilienceLogger {

    private final org.slf4j.Logger delegate;

    private ResilienceLogger(org.slf4j.Logger delegate) {
        this.delegate = delegate;
    }

    public static ResilienceLogger get(Class<?> clazz) {
        return new ResilienceLogger(LoggerFactory.getLogger(clazz));
    }

    public void trace(Object message) {
        if (delegate.isTraceEnabled()) {
            delegate.trace(new MessageMarker(message), "");
        }
    }

    public void trace(String message) {
        trace((Object) message);
    }

    public void trace(Object message, Throwable throwable) {
        if (delegate.isTraceEnabled()) {
            delegate.trace(new MessageMarker(message), "", throwable);
        }
    }

    public void trace(String message, Throwable throwable) {
        trace((Object) message, throwable);
    }

    public void debug(Object message) {
        if (delegate.isDebugEnabled()) {
            delegate.debug(new MessageMarker(message), "");
        }
    }

    public void debug(String message) {
        debug((Object) message);
    }

    public void debug(Object message, Throwable throwable) {
        if (delegate.isDebugEnabled()) {
            delegate.debug(new MessageMarker(message), "", throwable);
        }
    }

    public void debug(String message, Throwable throwable) {
        debug((Object) message, throwable);
    }

    public void info(Object message) {
        if (delegate.isInfoEnabled()) {
            delegate.info(new MessageMarker(message), "");
        }
    }

    public void info(String message) {
        info((Object) message);
    }

    public void info(Object message, Throwable throwable) {
        if (delegate.isInfoEnabled()) {
            delegate.info(new MessageMarker(message), "", throwable);
        }
    }

    public void info(String message, Throwable throwable) {
        info((Object) message, throwable);
    }

    public void warn(Object message) {
        if (delegate.isWarnEnabled()) {
            delegate.warn(new MessageMarker(message), "");
        }
    }

    public void warn(String message) {
        warn((Object) message);
    }

    public void warn(Object message, Throwable throwable) {
        if (delegate.isWarnEnabled()) {
            delegate.warn(new MessageMarker(message), "", throwable);
        }
    }

    public void warn(String message, Throwable throwable) {
        warn((Object) message, throwable);
    }

    public void error(Object message) {
        if (delegate.isErrorEnabled()) {
            delegate.error(new MessageMarker(message), "");
        }
    }

    public void error(String message) {
        error((Object) message);
    }

    public void error(Object message, Throwable throwable) {
        if (delegate.isErrorEnabled()) {
            delegate.error(new MessageMarker(message), "", throwable);
        }
    }

    public void error(String message, Throwable throwable) {
        error((Object) message, throwable);
    }
}
