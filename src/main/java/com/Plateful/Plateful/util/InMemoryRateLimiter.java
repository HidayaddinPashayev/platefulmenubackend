package com.Plateful.Plateful.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple sliding-window in-memory rate limiter keyed by client identifier
 */
@Component
public class InMemoryRateLimiter {

    private final Map<String, Window> clientKeyToWindow = new ConcurrentHashMap<>();

    private final int maxRequests;
    private final long windowMillis;

    public InMemoryRateLimiter(
            @Value("${rate.limit.orders.maxRequests:10}") int maxRequests,
            @Value("${rate.limit.orders.windowMillis:60000}") long windowMillis
    ) {
        this.maxRequests = maxRequests;
        this.windowMillis = windowMillis;
    }

    public boolean allow(String key) {
        long now = Instant.now().toEpochMilli();
        Window window = clientKeyToWindow.computeIfAbsent(key, k -> new Window(now, 0));
        synchronized (window) {
            if (now - window.windowStartMs >= windowMillis) {
                window.windowStartMs = now;
                window.count = 0;
            }
            if (window.count < maxRequests) {
                window.count++;
                return true;
            }
            return false;
        }
    }

    private static class Window {
        long windowStartMs;
        int count;
        Window(long windowStartMs, int count) {
            this.windowStartMs = windowStartMs;
            this.count = count;
        }
    }
}


