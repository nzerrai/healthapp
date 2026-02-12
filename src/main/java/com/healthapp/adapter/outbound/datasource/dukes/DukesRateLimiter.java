package com.healthapp.adapter.outbound.datasource.dukes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Rate limiter for Duke's Phytochemical Database API.
 * Implements token bucket algorithm to enforce 1,000 requests/hour limit.
 * Story 1.6: Duke's Source Adapter
 */
@Component
public class DukesRateLimiter {

    private static final Logger logger = LoggerFactory.getLogger(DukesRateLimiter.class);

    // Rate limit: 1,000 requests per hour
    private static final int MAX_REQUESTS_PER_HOUR = 1000;
    private static final long HOUR_IN_MILLIS = 3600 * 1000L; // 1 hour = 3,600,000 ms

    // Sliding window tracking
    private final AtomicInteger requestCount = new AtomicInteger(0);
    private volatile Instant windowStart = Instant.now();
    private final Lock lock = new ReentrantLock();

    /**
     * Acquire permission to make an API request.
     * Blocks if rate limit would be exceeded, waiting for window reset.
     *
     * @throws InterruptedException if thread is interrupted while waiting
     */
    public void acquire() throws InterruptedException {
        lock.lock();
        try {
            // Check if we need to reset the window
            Instant now = Instant.now();
            Duration elapsed = Duration.between(windowStart, now);

            if (elapsed.toMillis() >= HOUR_IN_MILLIS) {
                // Reset window
                windowStart = now;
                requestCount.set(0);
                logger.debug("Rate limit window reset. Requests available: {}", MAX_REQUESTS_PER_HOUR);
            }

            // Check if we're at the limit
            if (requestCount.get() >= MAX_REQUESTS_PER_HOUR) {
                // Calculate wait time until window resets
                long millisUntilReset = HOUR_IN_MILLIS - elapsed.toMillis();
                logger.warn("Rate limit reached ({} requests/hour). Waiting {}ms for window reset.",
                    MAX_REQUESTS_PER_HOUR, millisUntilReset);

                // Wait for window reset
                Thread.sleep(millisUntilReset);

                // Reset window after waiting
                windowStart = Instant.now();
                requestCount.set(0);
            }

            // Increment request count
            int currentCount = requestCount.incrementAndGet();

            if (currentCount % 100 == 0) {
                logger.info("Rate limiter: {} requests in current hour window", currentCount);
            }

        } finally {
            lock.unlock();
        }
    }

    /**
     * Try to acquire permission without blocking.
     *
     * @return true if permission granted, false if rate limit would be exceeded
     */
    public boolean tryAcquire() {
        lock.lock();
        try {
            // Check if we need to reset the window
            Instant now = Instant.now();
            Duration elapsed = Duration.between(windowStart, now);

            if (elapsed.toMillis() >= HOUR_IN_MILLIS) {
                // Reset window
                windowStart = now;
                requestCount.set(0);
            }

            // Check if we're at the limit
            if (requestCount.get() >= MAX_REQUESTS_PER_HOUR) {
                return false; // Rate limit exceeded
            }

            // Increment request count
            requestCount.incrementAndGet();
            return true;

        } finally {
            lock.unlock();
        }
    }

    /**
     * Get current request count in the current window.
     */
    public int getCurrentRequestCount() {
        return requestCount.get();
    }

    /**
     * Get remaining requests in current hour window.
     */
    public int getRemainingRequests() {
        int current = requestCount.get();
        return Math.max(0, MAX_REQUESTS_PER_HOUR - current);
    }

    /**
     * Get time until window reset in milliseconds.
     */
    public long getTimeUntilReset() {
        Instant now = Instant.now();
        Duration elapsed = Duration.between(windowStart, now);
        return Math.max(0, HOUR_IN_MILLIS - elapsed.toMillis());
    }

    /**
     * Reset rate limiter (for testing purposes).
     */
    public void reset() {
        lock.lock();
        try {
            windowStart = Instant.now();
            requestCount.set(0);
            logger.debug("Rate limiter manually reset");
        } finally {
            lock.unlock();
        }
    }
}
