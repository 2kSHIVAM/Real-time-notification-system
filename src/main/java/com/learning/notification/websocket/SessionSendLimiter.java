package com.learning.notification.websocket;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class SessionSendLimiter {

    private static final int MAX_PENDING = 100;

    private final Map<String, AtomicInteger> pendingCounts = new ConcurrentHashMap<>();

    public boolean tryAcquire(String connectionId) {
        AtomicInteger counter =
                pendingCounts.computeIfAbsent(connectionId, k -> new AtomicInteger(0));

        return counter.incrementAndGet() <= MAX_PENDING;
    }

    public void release(String connectionId) {
        AtomicInteger counter = pendingCounts.get(connectionId);
        if (counter != null) {
            counter.decrementAndGet();
        }
    }

    public void remove(String connectionId) {
        pendingCounts.remove(connectionId);
    }
}
