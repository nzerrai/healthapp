package com.healthapp.adapter.outbound.datasource.usda;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for UsadRateLimiter.
 * Story 1.4: USDA FoodData Central Source Adapter - AC#2
 * Tests rate limiting enforcement (1,000 requests/hour).
 */
class UsadRateLimiterTest {

    private UsadRateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        rateLimiter = new UsadRateLimiter();
        rateLimiter.reset(); // Reset for clean test state
    }

    @Test
    void shouldEnforceRateLimit() throws InterruptedException {
        // Given: Rate limiter with 1,000 req/hour limit
        int maxRequests = 1000;

        // When: Trying to acquire 1,000 requests
        for (int i = 0; i < maxRequests; i++) {
            boolean acquired = rateLimiter.tryAcquire();
            assertThat(acquired).isTrue();
        }

        // Then: 1,001st request should be denied
        boolean denied = rateLimiter.tryAcquire();
        assertThat(denied).isFalse();

        // And: Remaining requests should be 0
        assertThat(rateLimiter.getRemainingRequests()).isEqualTo(0);
        assertThat(rateLimiter.getCurrentRequestCount()).isEqualTo(maxRequests);
    }

    @Test
    void shouldResetWindowAfterOneHour() throws InterruptedException {
        // Given: 5 requests made
        for (int i = 0; i < 5; i++) {
            rateLimiter.tryAcquire();
        }
        assertThat(rateLimiter.getCurrentRequestCount()).isEqualTo(5);

        // When: Resetting window manually (simulates 1 hour passing)
        rateLimiter.reset();

        // Then: Counter should be reset
        assertThat(rateLimiter.getCurrentRequestCount()).isEqualTo(0);
        assertThat(rateLimiter.getRemainingRequests()).isEqualTo(1000);
    }

    @Test
    void shouldBlockWhenLimitExceeded() throws InterruptedException {
        // Given: Rate limit nearly reached (995 requests)
        for (int i = 0; i < 995; i++) {
            rateLimiter.tryAcquire();
        }

        // When: Acquiring 5 more requests (should succeed)
        for (int i = 0; i < 5; i++) {
            boolean acquired = rateLimiter.tryAcquire();
            assertThat(acquired).isTrue();
        }

        // Then: Next request should be blocked
        boolean blocked = rateLimiter.tryAcquire();
        assertThat(blocked).isFalse();
    }

    @Test
    void shouldTrackTimeUntilReset() {
        // When: Getting time until reset
        long timeUntilReset = rateLimiter.getTimeUntilReset();

        // Then: Should be positive and less than 1 hour (3,600,000 ms)
        assertThat(timeUntilReset).isGreaterThanOrEqualTo(0);
        assertThat(timeUntilReset).isLessThanOrEqualTo(3_600_000L);
    }

    @Test
    void shouldBeThreadSafe() throws InterruptedException {
        // Given: Multiple threads trying to acquire permits concurrently
        int threadCount = 10;
        int requestsPerThread = 100;
        Thread[] threads = new Thread[threadCount];

        // When: Launching concurrent requests
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < requestsPerThread; j++) {
                    rateLimiter.tryAcquire();
                }
            });
            threads[i].start();
        }

        // Wait for all threads
        for (Thread thread : threads) {
            thread.join();
        }

        // Then: Total count should be exactly threadCount * requestsPerThread
        assertThat(rateLimiter.getCurrentRequestCount()).isEqualTo(threadCount * requestsPerThread);
    }
}
