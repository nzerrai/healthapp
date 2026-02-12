package com.healthapp.adapter.outbound.retry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for retry policy with realistic scenarios.
 * AC#5 & #6: Retry Metrics, Monitoring, Adapter Integration
 *
 * Story 1.7: Retry Logic & Error Handling - Task 9
 */
@DisplayName("Retry Policy Integration Tests")
class RetryIntegrationTest {

    private ExponentialBackoffRetryPolicy retryPolicy;
    private CircuitBreaker circuitBreaker;

    @BeforeEach
    void setUp() {
        retryPolicy = new ExponentialBackoffRetryPolicy();
        circuitBreaker = new CircuitBreaker("integration-test-service", 3, 100, 2);
    }

    @Test
    @DisplayName("Should recover from transient API error (rate limiting)")
    void shouldRecoverFrom429Error() throws RetryableException, PermanentException {
        // Arrange - simulate API that rate limits then recovers
        AtomicInteger attemptCount = new AtomicInteger(0);

        // Act
        String result = retryPolicy.execute(() -> {
            int attempt = attemptCount.incrementAndGet();
            if (attempt == 1) {
                throw new RetryableException("Rate limited", null, 429);
            }
            return "success";
        });

        // Assert
        assertEquals("success", result);
        assertEquals(2, attemptCount.get()); // 1 failure + 1 success
    }

    @Test
    @DisplayName("Should fail on permanent auth error (401)")
    void shouldFailOnAuthError() {
        // Arrange - simulate permanent auth failure
        AtomicInteger attemptCount = new AtomicInteger(0);

        // Act & Assert
        assertThrows(PermanentException.class, () -> retryPolicy.execute(() -> {
            attemptCount.incrementAndGet();
            throw new PermanentException("Invalid API key", null, 401);
        }));

        // Only one attempt should be made
        assertEquals(1, attemptCount.get());
    }

    @Test
    @DisplayName("Should handle circuit breaker integration")
    void shouldIntegrateWithCircuitBreaker() throws CircuitBreakerOpenException {
        // Arrange - simulate service failures to open circuit
        for (int i = 0; i < 3; i++) {
            circuitBreaker.recordFailure();
        }

        // Act & Assert - circuit should be open
        assertEquals(CircuitBreaker.State.OPEN, circuitBreaker.getState());
        assertThrows(CircuitBreakerOpenException.class, circuitBreaker::checkAllowed);
    }

    @Test
    @DisplayName("Should combine retry and circuit breaker for resilience")
    void shouldCombineRetryAndCircuitBreaker() throws RetryableException, PermanentException, CircuitBreakerOpenException {
        // Arrange - service that sometimes works, sometimes doesn't
        AtomicInteger attemptCount = new AtomicInteger(0);

        // Act - first call succeeds after retry
        circuitBreaker.checkAllowed(); // Should succeed (circuit CLOSED)
        String result = retryPolicy.execute(() -> {
            circuitBreaker.checkAllowed(); // Check circuit state
            int attempt = attemptCount.incrementAndGet();
            if (attempt == 1) {
                circuitBreaker.recordFailure();
                throw new RetryableException("Transient error", null, 500);
            }
            circuitBreaker.recordSuccess();
            return "success";
        });

        // Assert
        assertEquals("success", result);
        assertEquals(2, attemptCount.get());
    }

    @Test
    @DisplayName("Should collect metrics across multiple operations")
    void shouldCollectMetricsAcrossOperations() throws RetryableException, PermanentException {
        // Arrange
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        // Act - multiple operations with different outcomes
        for (int i = 0; i < 3; i++) {
            final int iteration = i; // Make effectively final for lambda
            try {
                retryPolicy.execute(() -> {
                    if (iteration % 2 == 0) {
                        // Even iterations succeed
                        return "success-" + iteration;
                    } else {
                        // Odd iterations fail permanently
                        throw new PermanentException("Permanent failure");
                    }
                });
                successCount.incrementAndGet();
            } catch (PermanentException e) {
                failureCount.incrementAndGet();
            }
        }

        // Assert
        RetryPolicy.RetryStatistics stats = retryPolicy.getStatistics();
        assertEquals(3, successCount.get() + failureCount.get()); // Total operations
        assertTrue(stats.totalAttempts() >= 3); // At least 3 attempts
    }

    @Test
    @DisplayName("Should timeout long-running operations due to max total time")
    void shouldTimeoutLongRunningOperations() {
        // Arrange - policy with total time limit that will be exceeded by retries
        // First attempt succeeds after initial sleep, subsequent ones add backoff delays
        ExponentialBackoffRetryPolicy limitedTimePolicy =
            new ExponentialBackoffRetryPolicy(5, 50, 2.0, 200, 0); // 200ms total limit, 50ms initial backoff

        AtomicInteger attemptCount = new AtomicInteger(0);
        long startMs = System.currentTimeMillis();

        // Act & Assert
        assertThrows(RetryableException.class, () -> limitedTimePolicy.execute(() -> {
            attemptCount.incrementAndGet();
            throw new RetryableException("Always fails"); // Will keep retrying with increasing backoff
        }));

        long elapsedMs = System.currentTimeMillis() - startMs;

        // Should timeout due to max total time, not exhaust retries
        assertTrue(elapsedMs >= 200); // Should take at least 200ms before timing out
        assertTrue(attemptCount.get() < 5); // Should not use all 5 retries
    }

    @Test
    @DisplayName("Should handle concurrent retry operations safely")
    void shouldHandleConcurrentRetries() throws InterruptedException {
        // Arrange
        AtomicInteger successCount = new AtomicInteger(0);
        int threadCount = 5;

        // Act - spawn multiple threads doing retries
        Thread[] threads = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            threads[i] = new Thread(() -> {
                try {
                    retryPolicy.execute(() -> {
                        if (threadId % 2 == 0) {
                            return "success-" + threadId;
                        } else {
                            throw new RetryableException("Transient");
                        }
                    });
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    // Ignore
                }
            });
            threads[i].start();
        }

        // Wait for all threads
        for (Thread thread : threads) {
            thread.join();
        }

        // Assert
        assertTrue(successCount.get() > 0); // Some operations succeeded
        RetryPolicy.RetryStatistics stats = retryPolicy.getStatistics();
        assertTrue(stats.totalAttempts() > 0);
    }

    @Test
    @DisplayName("Should preserve exception cause chain through retries")
    void shouldPreserveExceptionCauseChain() {
        // Arrange
        RuntimeException originalCause = new RuntimeException("Original error");
        AtomicInteger attemptCount = new AtomicInteger(0);

        // Act & Assert - after exhausting retries, the cause chain should be preserved
        try {
            retryPolicy.execute(() -> {
                attemptCount.incrementAndGet();
                throw new RetryableException("Wrapped", originalCause);
            });
            fail("Should have thrown RetryableException");
        } catch (RetryableException e) {
            // Final exception is thrown after retries exhausted
            // It wraps the last attempt's exception in the cause chain
            assertNotNull(e.getMessage());
            assertTrue(e.getCause() instanceof RetryableException);
            assertEquals("Wrapped", ((RetryableException) e.getCause()).getMessage());
            assertEquals(originalCause, ((RetryableException) e.getCause()).getCause());
            assertEquals(3, attemptCount.get()); // All retries exhausted
        } catch (Exception e) {
            fail("Should have thrown RetryableException, got: " + e.getClass().getName());
        }
    }

    @Test
    @DisplayName("Should record metrics with accurate timing")
    void shouldRecordMetricsWithAccurateTiming() throws RetryableException, PermanentException {
        // Arrange
        long startMs = System.currentTimeMillis();

        // Act
        retryPolicy.execute(() -> "immediate-success");

        long elapsedMs = System.currentTimeMillis() - startMs;

        // Assert
        RetryPolicy.RetryStatistics stats = retryPolicy.getStatistics();
        assertEquals(1, stats.totalAttempts());
        assertEquals(1, stats.successfulAttempts());
        assertTrue(stats.totalTimeMs() <= elapsedMs + 50); // Allow 50ms margin
    }
}
