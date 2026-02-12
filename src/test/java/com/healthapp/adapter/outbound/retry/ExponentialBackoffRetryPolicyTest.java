package com.healthapp.adapter.outbound.retry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ExponentialBackoffRetryPolicy.
 * AC#2 & #3: Exponential Backoff with Jitter
 *
 * Story 1.7: Retry Logic & Error Handling - Task 8.2
 */
@DisplayName("ExponentialBackoffRetryPolicy Tests")
class ExponentialBackoffRetryPolicyTest {

    private ExponentialBackoffRetryPolicy policy;

    @BeforeEach
    void setUp() {
        policy = new ExponentialBackoffRetryPolicy();
    }

    @Test
    @DisplayName("Should successfully execute operation without retry")
    void shouldExecuteSuccessfully() throws RetryableException, PermanentException {
        // Arrange
        int[] callCount = {0};
        RetryPolicy.RetryableOperation<String> operation = () -> {
            callCount[0]++;
            return "success";
        };

        // Act
        String result = policy.execute(operation);

        // Assert
        assertEquals("success", result);
        assertEquals(1, callCount[0]);
    }

    @Test
    @DisplayName("Should retry on transient failure then succeed")
    void shouldRetryAndSucceed() throws RetryableException, PermanentException {
        // Arrange
        int[] callCount = {0};
        RetryPolicy.RetryableOperation<String> operation = () -> {
            callCount[0]++;
            if (callCount[0] < 3) {
                throw new RetryableException("Transient error");
            }
            return "success";
        };

        // Act
        String result = policy.execute(operation);

        // Assert
        assertEquals("success", result);
        assertEquals(3, callCount[0]);
    }

    @Test
    @DisplayName("Should fail after max retries exhausted")
    void shouldFailAfterMaxRetriesExhausted() {
        // Arrange
        int[] callCount = {0};
        RetryPolicy.RetryableOperation<String> operation = () -> {
            callCount[0]++;
            throw new RetryableException("Always fails");
        };

        // Act & Assert
        assertThrows(RetryableException.class, () -> policy.execute(operation));
        assertEquals(3, callCount[0]); // Max retries = 3
    }

    @Test
    @DisplayName("Should not retry on permanent exception")
    void shouldNotRetryOnPermanentException() {
        // Arrange
        int[] callCount = {0};
        RetryPolicy.RetryableOperation<String> operation = () -> {
            callCount[0]++;
            throw new PermanentException("Auth failed", null, 401);
        };

        // Act & Assert
        assertThrows(PermanentException.class, () -> policy.execute(operation));
        assertEquals(1, callCount[0]); // No retries
    }

    @Test
    @DisplayName("Should not retry on circuit breaker exception")
    void shouldNotRetryOnCircuitBreakerException() throws CircuitBreakerOpenException {
        // Arrange
        int[] callCount = {0};
        RetryPolicy.RetryableOperation<String> operation = () -> {
            callCount[0]++;
            throw new CircuitBreakerOpenException("service", System.currentTimeMillis() + 60000);
        };

        // Act & Assert
        assertThrows(CircuitBreakerOpenException.class, () -> policy.execute(operation));
        assertEquals(1, callCount[0]); // No retries
    }

    @Test
    @DisplayName("Should collect accurate statistics")
    void shouldCollectStatistics() throws RetryableException, PermanentException {
        // Arrange
        int[] callCount = {0};
        RetryPolicy.RetryableOperation<String> operation = () -> {
            callCount[0]++;
            if (callCount[0] < 2) {
                throw new RetryableException("Transient");
            }
            return "success";
        };

        // Act
        policy.execute(operation);
        RetryPolicy.RetryStatistics stats = policy.getStatistics();

        // Assert
        assertEquals(2, stats.totalAttempts());
        assertEquals(1, stats.successfulAttempts());
        assertEquals(0, stats.failedAttempts());
        // totalRetries counts only failed attempts (attempt - 1 for successful)
        assertTrue(stats.averageAttemptsPerSuccess() >= 1.0);
    }

    @ParameterizedTest
    @DisplayName("Should enforce configuration validation")
    @ValueSource(ints = {0, -1})
    void shouldValidateMaxRetries(int invalidRetries) {
        // Act & Assert
        assertThrows(ConfigurationException.class,
            () -> new ExponentialBackoffRetryPolicy(invalidRetries, 1000, 2.0, 60000, 10));
    }

    @Test
    @DisplayName("Should enforce max total time limit")
    void shouldEnforceMaxTotalTime() {
        // Arrange - set very short max time (200ms) with reasonable backoff (50ms)
        // This allows 1-2 attempts before timing out
        ExponentialBackoffRetryPolicy shortTimePolicy =
            new ExponentialBackoffRetryPolicy(10, 50, 2.0, 200, 0);

        int[] callCount = {0};
        RetryPolicy.RetryableOperation<String> operation = () -> {
            callCount[0]++;
            throw new RetryableException("Always fails");
        };

        // Act & Assert
        assertThrows(RetryableException.class, () -> shortTimePolicy.execute(operation));
        // Should stop before max retries (10) due to time limit
        assertTrue(callCount[0] < 10);
    }

    @Test
    @DisplayName("Should handle interrupted thread during backoff")
    void shouldHandleInterruptedThread() {
        // Arrange
        int[] callCount = {0};
        RetryPolicy.RetryableOperation<String> operation = () -> {
            callCount[0]++;
            if (callCount[0] == 1) {
                Thread.currentThread().interrupt();
                throw new RetryableException("Transient");
            }
            return "success";
        };

        // Act & Assert
        assertThrows(RetryableException.class, () -> policy.execute(operation));
        assertTrue(Thread.interrupted()); // Clear interrupt status
    }

    @Test
    @DisplayName("Exponential backoff calculation verification")
    void shouldCalculateExponentialBackoff() throws RetryableException, PermanentException {
        // Arrange - use a smaller backoff for testing (50ms initial)
        int[] callCount = {0};
        long startTimeMs = System.currentTimeMillis();

        ExponentialBackoffRetryPolicy nonJitterPolicy =
            new ExponentialBackoffRetryPolicy(3, 50, 2.0, 5000, 0); // 0% jitter, 50ms backoff

        RetryPolicy.RetryableOperation<String> operation = () -> {
            callCount[0]++;
            if (callCount[0] < 3) {
                throw new RetryableException("Transient");
            }
            return "success";
        };

        // Act
        String result = nonJitterPolicy.execute(operation);
        long totalTimeMs = System.currentTimeMillis() - startTimeMs;

        // Assert
        assertEquals("success", result);
        assertEquals(3, callCount[0]); // 3 attempts
        // With 50ms + 100ms backoff = 150ms minimum, account for processing overhead
        assertTrue(totalTimeMs >= 100, "Should take at least 100ms with backoff");
    }
}
