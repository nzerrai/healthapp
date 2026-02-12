package com.healthapp.adapter.outbound.datasource.usda;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Rate limiter for USDA FoodData Central API.
 * Implements token bucket algorithm to enforce 1,000 requests/hour limit.
 * Story 1.4: USDA FoodData Central Source Adapter - AC#2
 */
@Component
public class UsadRateLimiter {

    private static final Logger logger = LoggerFactory.getLogger(UsadRateLimiter.class);

    // Rate limit: 1,000 requests per hour (USDA official limit)
    private static final int MAX_REQUESTS_PER_HOUR = 1000;
    private static final long HOUR_IN_MILLIS = 3600 * 1000L; // 1 hour = 3,600,000 ms

    // Sliding window tracking
    private final AtomicInteger requestCount = new AtomicInteger(0);
    private volatile Instant windowStart = Instant.now();
    private final Lock lock = new ReentrantLock();

    /**
     * Acquire permission to make an API request with timeout protection.
     * Blocks if rate limit would be exceeded, waiting for window reset up to timeoutMillis.
     *
     * @param timeoutMillis maximum time to wait (prevents indefinite blocking on >1hour batches)
     * @throws InterruptedException if thread is interrupted while waiting
     * @throws TimeoutException if timeout exceeded before acquiring permission
     */
    public void acquireWithTimeout(long timeoutMillis) throws InterruptedException, TimeoutException {
        if (!lock.tryLock(timeoutMillis, TimeUnit.MILLISECONDS)) {
            throw new TimeoutException("Rate limiter acquire timeout after " + timeoutMillis + "ms");
        }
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
                long actualWaitTime = Math.min(millisUntilReset, timeoutMillis / 2); // Use half of timeout budget

                logger.warn("Rate limit reached ({} requests/hour). Waiting {}ms for window reset.",
                    MAX_REQUESTS_PER_HOUR, actualWaitTime);

                // Wait for window reset with timeout protection
                Thread.sleep(actualWaitTime);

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
     * Acquire permission to make an API request.
     * Blocks if rate limit would be exceeded, waiting for window reset.
     * <strong>Deprecated:</strong> Use {@link #acquireWithTimeout(long)} for batch jobs to prevent hanging on >1hour batches.
     *
     * @throws InterruptedException if thread is interrupted while waiting
     */
    @Deprecated(since = "1.4", forRemoval = false)
    public void acquire() throws InterruptedException {
        try {
            acquireWithTimeout(60 * 60 * 1000); // 1 hour default timeout for backward compatibility
        } catch (TimeoutException e) {
            throw new InterruptedException("Rate limiter timeout: " + e.getMessage());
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
