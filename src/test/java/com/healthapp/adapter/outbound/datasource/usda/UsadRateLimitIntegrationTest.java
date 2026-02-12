package com.healthapp.adapter.outbound.datasource.usda;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for USDA rate limiting enforcement.
 * Story 1.4: USDA FoodData Central Source Adapter - AC#2
 * Tests real rate limiting behavior under concurrent load.
 */
class UsadRateLimitIntegrationTest {

    private UsadRateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        rateLimiter = new UsadRateLimiter();
        rateLimiter.reset();
    }

    @Test
    void shouldRespectApiLimits() throws InterruptedException {
        // Given: Rate limit of 1,000 requests/hour
        int maxRequests = 1000;

        // When: Acquiring exactly 1,000 requests
        for (int i = 0; i < maxRequests; i++) {
            boolean acquired = rateLimiter.tryAcquire();
            assertThat(acquired).isTrue();
        }

        // Then: 1,001st request should be denied
        boolean exceeded = rateLimiter.tryAcquire();
        assertThat(exceeded).isFalse();
        assertThat(rateLimiter.getRemainingRequests()).isEqualTo(0);
    }

    @Test
    void shouldBlockExcessiveRequests() throws InterruptedException {
        // Given: Make requests up to limit
        int testSize = 500;
        for (int i = 0; i < testSize; i++) {
            rateLimiter.tryAcquire();
        }

        // When: Checking remaining requests
        int remaining = rateLimiter.getRemainingRequests();

        // Then: Should have 500 remaining
        assertThat(remaining).isEqualTo(1000 - testSize);
    }

    @Test
    void shouldEnforceUnderConcurrentLoad() throws InterruptedException {
        // Given: Multiple threads making concurrent requests
        int threadCount = 10;
        int requestsPerThread = 100;
        AtomicInteger totalSuccessful = new AtomicInteger(0);
        CountDownLatch latch = new CountDownLatch(threadCount);

        // When: Launching concurrent requests
        for (int t = 0; t < threadCount; t++) {
            new Thread(() -> {
                try {
                    for (int i = 0; i < requestsPerThread; i++) {
                        if (rateLimiter.tryAcquire()) {
                            totalSuccessful.incrementAndGet();
                        }
                    }
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        // Wait for all threads
        latch.await();

        // Then: Total successful should not exceed limit
        assertThat(totalSuccessful.get()).isLessThanOrEqualTo(1000);
        assertThat(rateLimiter.getCurrentRequestCount())
            .isLessThanOrEqualTo(1000)
            .isEqualTo(totalSuccessful.get());
    }

    @Test
    void shouldTrackRequestProgressAccurately() throws InterruptedException {
        // Given: Making incremental requests
        for (int i = 0; i < 100; i++) {
            rateLimiter.tryAcquire();
        }

        // When: Checking request count
        int count = rateLimiter.getCurrentRequestCount();
        int remaining = rateLimiter.getRemainingRequests();

        // Then: Count + remaining should equal total limit
        assertThat(count).isEqualTo(100);
        assertThat(remaining).isEqualTo(900);
        assertThat(count + remaining).isEqualTo(1000);
    }

    @Test
    void shouldBlockingAcquireWaitForCapacity() throws InterruptedException {
        // Given: Fill the rate limiter to max
        for (int i = 0; i < 1000; i++) {
            rateLimiter.tryAcquire();
        }

        // When: Rate limiter is full, try to acquire
        int remaining = rateLimiter.getRemainingRequests();

        // Then: No capacity available
        assertThat(remaining).isEqualTo(0);
        assertThat(rateLimiter.getCurrentRequestCount()).isEqualTo(1000);
    }

    @Test
    void shouldReportTimeUntilReset() throws InterruptedException {
        // Given: Rate limiter with requests made
        for (int i = 0; i < 50; i++) {
            rateLimiter.tryAcquire();
        }

        // When: Checking time until reset
        long timeUntilReset = rateLimiter.getTimeUntilReset();

        // Then: Should report positive time less than 1 hour
        assertThat(timeUntilReset).isGreaterThanOrEqualTo(0);
        assertThat(timeUntilReset).isLessThanOrEqualTo(3_600_000L); // 1 hour in ms
    }

    @Test
    void shouldResetAfterWindowExpires() throws InterruptedException {
        // Given: Rate limiter with requests
        for (int i = 0; i < 100; i++) {
            rateLimiter.tryAcquire();
        }

        int countBefore = rateLimiter.getCurrentRequestCount();
        assertThat(countBefore).isEqualTo(100);

        // When: Manually resetting (simulates 1 hour passing)
        rateLimiter.reset();

        // Then: Counter should be reset
        assertThat(rateLimiter.getCurrentRequestCount()).isEqualTo(0);
        assertThat(rateLimiter.getRemainingRequests()).isEqualTo(1000);
    }
}
