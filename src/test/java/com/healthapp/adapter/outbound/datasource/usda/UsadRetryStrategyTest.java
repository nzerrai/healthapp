package com.healthapp.adapter.outbound.datasource.usda;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests for UsadRetryStrategy.
 * Story 1.4: USDA FoodData Central Source Adapter - AC#2
 * Tests exponential backoff retry logic on 429 errors.
 */
class UsadRetryStrategyTest {

    private UsadRetryStrategy retryStrategy;

    @BeforeEach
    void setUp() {
        retryStrategy = new UsadRetryStrategy();
    }

    @Test
    void shouldRetryOn429Errors() throws UsadApiException {
        // Given: Request that fails twice with 429, then succeeds
        AtomicInteger attemptCount = new AtomicInteger(0);
        String expectedResult = "success";

        // When: Executing with retry
        String result = retryStrategy.executeWithRetry(() -> {
            int attempt = attemptCount.incrementAndGet();
            if (attempt <= 2) {
                throw UsadApiException.rateLimitExceeded("/test");
            }
            return expectedResult;
        });

        // Then: Should succeed after 3 attempts
        assertThat(result).isEqualTo(expectedResult);
        assertThat(attemptCount.get()).isEqualTo(3);
    }

    @Test
    void shouldRetryOn5xxErrors() throws UsadApiException {
        // Given: Request that fails with 500, then succeeds
        AtomicInteger attemptCount = new AtomicInteger(0);

        // When: Executing with retry
        String result = retryStrategy.executeWithRetry(() -> {
            int attempt = attemptCount.incrementAndGet();
            if (attempt == 1) {
                throw UsadApiException.apiUnavailable("/test", 500, new RuntimeException("Server error"));
            }
            return "success";
        });

        // Then: Should succeed after 2 attempts
        assertThat(result).isEqualTo("success");
        assertThat(attemptCount.get()).isEqualTo(2);
    }

    @Test
    void shouldNotRetryOn4xxErrors() {
        // Given: Request that fails with 401 (authentication error)
        AtomicInteger attemptCount = new AtomicInteger(0);

        // When/Then: Should fail immediately without retry
        assertThatThrownBy(() -> retryStrategy.executeWithRetry(() -> {
            attemptCount.incrementAndGet();
            throw UsadApiException.authenticationFailed("/test");
        }))
            .isInstanceOf(UsadApiException.class)
            .hasMessageContaining("Authentication failed");

        // Only 1 attempt (no retries)
        assertThat(attemptCount.get()).isEqualTo(1);
    }

    @Test
    void shouldExhaustRetriesAndFail() {
        // Given: Request that always fails with 429
        AtomicInteger attemptCount = new AtomicInteger(0);

        // When/Then: Should fail after max retries (3)
        assertThatThrownBy(() -> retryStrategy.executeWithRetry(() -> {
            attemptCount.incrementAndGet();
            throw UsadApiException.rateLimitExceeded("/test");
        }))
            .isInstanceOf(UsadApiException.class)
            .hasMessageContaining("All 3 retry attempts exhausted");

        // Should have made 3 attempts
        assertThat(attemptCount.get()).isEqualTo(3);
    }

    @Test
    void shouldApplyExponentialBackoff() throws UsadApiException {
        // Given: Request that tracks timing between attempts
        AtomicInteger attemptCount = new AtomicInteger(0);
        long[] attemptTimes = new long[3];

        // When: Executing with retry
        retryStrategy.executeWithRetry(() -> {
            int attempt = attemptCount.getAndIncrement();
            attemptTimes[attempt] = System.currentTimeMillis();

            if (attempt < 2) {
                throw UsadApiException.rateLimitExceeded("/test");
            }
            return "success";
        });

        // Then: Verify exponential backoff timing (approximate)
        // Attempt 1 → 2: ~1000ms (1s backoff)
        // Attempt 2 → 3: ~2000ms (2s backoff)
        long delay1 = attemptTimes[1] - attemptTimes[0];
        long delay2 = attemptTimes[2] - attemptTimes[1];

        assertThat(delay1).isGreaterThanOrEqualTo(900).isLessThan(1500); // ~1s with tolerance
        assertThat(delay2).isGreaterThanOrEqualTo(1800).isLessThan(2500); // ~2s with tolerance
    }

    @Test
    void shouldHandleInterruptedException() {
        // Given: Current thread will be interrupted
        Thread testThread = Thread.currentThread();
        AtomicInteger attemptCount = new AtomicInteger(0);

        // Schedule interrupt during retry
        new Thread(() -> {
            try {
                Thread.sleep(100);
                testThread.interrupt();
            } catch (InterruptedException ignored) {
            }
        }).start();

        // When/Then: Should throw UsadApiException with "interrupted" message
        assertThatThrownBy(() -> retryStrategy.executeWithRetry(() -> {
            attemptCount.incrementAndGet();
            throw UsadApiException.rateLimitExceeded("/test");
        }))
            .isInstanceOf(UsadApiException.class)
            .hasMessageContaining("Retry interrupted");

        // Clear interrupt flag
        Thread.interrupted();
    }
}
