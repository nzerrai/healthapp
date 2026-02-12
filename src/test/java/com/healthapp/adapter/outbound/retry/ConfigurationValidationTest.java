package com.healthapp.adapter.outbound.retry;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for retry configuration validation.
 * AC#5: Configuration Management
 *
 * Story 1.7: Retry Logic & Error Handling - Task 8.5
 */
@DisplayName("Retry Configuration Validation")
class ConfigurationValidationTest {

    @Test
    @DisplayName("Should create policy with default configuration")
    void shouldCreateWithDefaults() {
        // Act
        ExponentialBackoffRetryPolicy policy = new ExponentialBackoffRetryPolicy();

        // Assert
        assertNotNull(policy);
        assertNotNull(policy.getStatistics());
    }

    @Test
    @DisplayName("Should create policy with custom configuration")
    void shouldCreateWithCustomConfiguration() {
        // Act
        ExponentialBackoffRetryPolicy policy = new ExponentialBackoffRetryPolicy(
            5, 500L, 2.5, 120000L, 15.0
        );

        // Assert
        assertNotNull(policy);
    }

    @ParameterizedTest
    @DisplayName("Should reject invalid max retries")
    @CsvSource({
        "0",
        "-1",
        "-100"
    })
    void shouldRejectInvalidMaxRetries(int maxRetries) {
        // Act & Assert
        assertThrows(ConfigurationException.class,
            () -> new ExponentialBackoffRetryPolicy(maxRetries, 1000, 2.0, 60000, 10)
        );
    }

    @ParameterizedTest
    @DisplayName("Should reject invalid initial backoff")
    @CsvSource({
        "0",
        "-1",
        "-1000"
    })
    void shouldRejectInvalidInitialBackoff(long initialBackoff) {
        // Act & Assert
        assertThrows(ConfigurationException.class,
            () -> new ExponentialBackoffRetryPolicy(3, initialBackoff, 2.0, 60000, 10)
        );
    }

    @ParameterizedTest
    @DisplayName("Should reject invalid backoff multiplier")
    @CsvSource({
        "1.0",     // Must be > 1.0
        "0.5",
        "-2.0"
    })
    void shouldRejectInvalidMultiplier(double multiplier) {
        // Act & Assert
        assertThrows(ConfigurationException.class,
            () -> new ExponentialBackoffRetryPolicy(3, 1000, multiplier, 60000, 10)
        );
    }

    @ParameterizedTest
    @DisplayName("Should reject invalid max total time")
    @CsvSource({
        "0",
        "-1",
        "-60000"
    })
    void shouldRejectInvalidMaxTotalTime(long maxTime) {
        // Act & Assert
        assertThrows(ConfigurationException.class,
            () -> new ExponentialBackoffRetryPolicy(3, 1000, 2.0, maxTime, 10)
        );
    }

    @ParameterizedTest
    @DisplayName("Should reject invalid jitter percent")
    @CsvSource({
        "-1.0",
        "51.0",
        "100.0"
    })
    void shouldRejectInvalidJitterPercent(double jitter) {
        // Act & Assert
        assertThrows(ConfigurationException.class,
            () -> new ExponentialBackoffRetryPolicy(3, 1000, 2.0, 60000, jitter)
        );
    }

    @Test
    @DisplayName("Should accept valid jitter boundaries")
    void shouldAcceptValidJitterBoundaries() {
        // Act & Assert - 0% jitter should work
        assertNotNull(new ExponentialBackoffRetryPolicy(3, 1000, 2.0, 60000, 0.0));

        // Act & Assert - 50% jitter should work
        assertNotNull(new ExponentialBackoffRetryPolicy(3, 1000, 2.0, 60000, 50.0));
    }

    @Test
    @DisplayName("Should create circuit breaker with default configuration")
    void shouldCreateCircuitBreakerWithDefaults() {
        // Act
        CircuitBreaker breaker = new CircuitBreaker("test-service");

        // Assert
        assertNotNull(breaker);
        assertEquals(CircuitBreaker.State.CLOSED, breaker.getState());
    }

    @Test
    @DisplayName("Should create circuit breaker with custom configuration")
    void shouldCreateCircuitBreakerWithCustomConfiguration() {
        // Act
        CircuitBreaker breaker = new CircuitBreaker("test-service", 10, 120000L, 5);

        // Assert
        assertNotNull(breaker);
        assertEquals(CircuitBreaker.State.CLOSED, breaker.getState());
    }

    @ParameterizedTest
    @DisplayName("Should reject invalid circuit breaker failure threshold")
    @CsvSource({
        "0",
        "-1"
    })
    void shouldRejectInvalidFailureThreshold(int threshold) {
        // Act & Assert
        assertThrows(ConfigurationException.class,
            () -> new CircuitBreaker("service", threshold, 60000, 3)
        );
    }

    @ParameterizedTest
    @DisplayName("Should reject invalid circuit breaker open duration")
    @CsvSource({
        "0",
        "-1"
    })
    void shouldRejectInvalidOpenDuration(long duration) {
        // Act & Assert
        assertThrows(ConfigurationException.class,
            () -> new CircuitBreaker("service", 5, duration, 3)
        );
    }

    @ParameterizedTest
    @DisplayName("Should reject invalid circuit breaker half-open limit")
    @CsvSource({
        "0",
        "-1"
    })
    void shouldRejectInvalidHalfOpenLimit(int limit) {
        // Act & Assert
        assertThrows(ConfigurationException.class,
            () -> new CircuitBreaker("service", 5, 60000, limit)
        );
    }

    @Test
    @DisplayName("Should validate all parameters together")
    void shouldValidateAllParametersTogether() {
        // Arrange - multiple invalid parameters
        // Act & Assert - should catch first invalid parameter
        assertThrows(ConfigurationException.class,
            () -> new ExponentialBackoffRetryPolicy(-5, -1000, 0.5, -60000, 100.0)
        );
    }
}
