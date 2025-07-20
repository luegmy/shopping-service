package com.gage.shopping.service.infrastructure.util;

import io.netty.handler.timeout.ReadTimeoutException;
import io.netty.handler.timeout.WriteTimeoutException;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.util.Optional;
import java.util.Set;

public final class NetworkExceptionUtils {

    private NetworkExceptionUtils() {
    }

    private static final Set<Class<?>> TIMEOUT_EXCEPTIONS = Set.of(
            SocketTimeoutException.class,
            ReadTimeoutException.class,
            WriteTimeoutException.class,
            ConnectException.class
    );

    public static boolean isTimeout(Throwable t) {
        Throwable cause = Optional.ofNullable(t.getCause()).orElse(t);
        return TIMEOUT_EXCEPTIONS.stream()
                .anyMatch(e -> e.isAssignableFrom(cause.getClass()));
    }
}

