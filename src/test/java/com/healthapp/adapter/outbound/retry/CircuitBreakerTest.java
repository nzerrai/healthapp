package com.healthapp.adapter.outbound.retry;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for CircuitBreaker state machine.
 * AC#2: Circuit Breaker Pattern Implementation - States: CLOSED, OPEN, HALF_OPEN
 *
 * Story 1.7: Retry Logic & Error Handling - Task 8.3
 */
@DisplayName("CircuitBreaker State Transitions")
class CircuitBreakerTest {

    private CircuitBreaker breaker;

    @BeforeEach
    void setUp() {
        breaker = new CircuitBreaker("test-service", 3, 100, 2);
    }

    @Test
    @DisplayName("Should start in CLOSED state")
    void shouldStartClosed() {
        assertEquals(CircuitBreaker.State.CLOSED, breaker.getState());
    }

    @Test
    @DisplayName("Should allow requests in CLOSED state")
    void shouldAllowRequestsWhenClosed() {
        // Act & Assert - should not throw
        assertDoesNotThrow(() -> breaker.checkAllowed());
    }

    @Test
    @DisplayName("Should reset failure count on success in CLOSED state")
    void shouldResetFailureCountOnSuccess() throws CircuitBreakerOpenException {
        // Arrange
        breaker.recordFailure();
        breaker.recordFailure();

        // Act
        breaker.recordSuccess();

        // Assert - can allow more failures without opening
        breaker.recordFailure(); // Count = 1 (reset to 0, then incremented)
        assertEquals(CircuitBreaker.State.CLOSED, breaker.getState());
    }

    @Test
    @DisplayName("Should open after failure threshold exceeded")
    void shouldOpenAfterThresholdExceeded() throws CircuitBreakerOpenException {
        // Arrange & Act - exceed threshold (3 failures)
        breaker.recordFailure();
        breaker.recordFailure();
        breaker.recordFailure();

        // Assert
        assertEquals(CircuitBreaker.State.OPEN, breaker.getState());
    }

    @Test
    @DisplayName("Should reject requests when OPEN")
    void shouldRejectRequestsWhenOpen() throws CircuitBreakerOpenException {
        // Arrange - open the circuit
        breaker.recordFailure();
        breaker.recordFailure();
        breaker.recordFailure();

        // Act & Assert
        assertThrows(CircuitBreakerOpenException.class, () -> breaker.checkAllowed());
    }

    @Test
    @DisplayName("Should transition from OPEN to HALF_OPEN after timeout")
    void shouldTransitionToHalfOpenAfterTimeout() throws CircuitBreakerOpenException, InterruptedException {
        // Arrange - open the circuit
        breaker.recordFailure();
        breaker.recordFailure();
        breaker.recordFailure();
        assertEquals(CircuitBreaker.State.OPEN, breaker.getState());

        // Act - wait for open duration to pass (100ms)
        Thread.sleep(150);
        breaker.checkAllowed(); // This should trigger transition

        // Assert
        assertEquals(CircuitBreaker.State.HALF_OPEN, breaker.getState());
    }

    @Test
    @DisplayName("Should allow limited requests in HALF_OPEN state")
    void shouldAllowLimitedRequestsInHalfOpen() throws CircuitBreakerOpenException, InterruptedException {
        // Arrange - transition to half-open
        breaker.recordFailure();
        breaker.recordFailure();
        breaker.recordFailure();
        Thread.sleep(150);
        breaker.checkAllowed();

        // Act & Assert - allow 2 requests (half-open limit)
        assertDoesNotThrow(() -> breaker.checkAllowed());
        assertDoesNotThrow(() -> breaker.checkAllowed());
        // Third request should be rejected
        assertThrows(CircuitBreakerOpenException.class, () -> breaker.checkAllowed());
    }

    @Test
    @DisplayName("Should return to CLOSED on success in HALF_OPEN")
    void shouldReturnToClosedOnSuccessInHalfOpen() throws CircuitBreakerOpenException, InterruptedException {
        // Arrange - transition to half-open
        breaker.recordFailure();
        breaker.recordFailure();
        breaker.recordFailure();
        Thread.sleep(150);
        breaker.checkAllowed();
        assertEquals(CircuitBreaker.State.HALF_OPEN, breaker.getState());

        // Act - record success
        breaker.recordSuccess();

        // Assert
        assertEquals(CircuitBreaker.State.CLOSED, breaker.getState());
    }

    @Test
    @DisplayName("Should reopen on failure in HALF_OPEN")
    void shouldReopenOnFailureInHalfOpen() throws CircuitBreakerOpenException, InterruptedException {
        // Arrange - transition to half-open
        breaker.recordFailure();
        breaker.recordFailure();
        breaker.recordFailure();
        Thread.sleep(150);
        breaker.checkAllowed();
        assertEquals(CircuitBreaker.State.HALF_OPEN, breaker.getState());

        // Act - record failure
        breaker.recordFailure();

        // Assert
        assertEquals(CircuitBreaker.State.OPEN, breaker.getState());
    }

    @Test
    @DisplayName("Should provide metrics")
    void shouldProvideMetrics() throws CircuitBreakerOpenException {
        // Arrange
        breaker.recordFailure();
        breaker.recordFailure();
        breaker.recordFailure();

        // Act
        CircuitBreaker.CircuitBreakerMetrics metrics = breaker.getMetrics();

        // Assert
        assertEquals("test-service", metrics.serviceName());
        assertEquals(CircuitBreaker.State.OPEN, metrics.state());
        assertTrue(metrics.totalOpens() > 0);
        assertEquals(0, metrics.totalRecoveries());
    }

    @Test
    @DisplayName("Should allow manual reset")
    void shouldAllowManualReset() throws CircuitBreakerOpenException {
        // Arrange - open the circuit
        breaker.recordFailure();
        breaker.recordFailure();
        breaker.recordFailure();
        assertEquals(CircuitBreaker.State.OPEN, breaker.getState());

        // Act
        breaker.reset();

        // Assert
        assertEquals(CircuitBreaker.State.CLOSED, breaker.getState());
        assertDoesNotThrow(() -> breaker.checkAllowed());
    }

    @Test
    @DisplayName("Should track recovery count")
    void shouldTrackRecoveryCount() throws CircuitBreakerOpenException, InterruptedException {
        // Act & Assert - cycle: open -> half-open -> closed
        breaker.recordFailure();
        breaker.recordFailure();
        breaker.recordFailure();
        Thread.sleep(150);
        breaker.checkAllowed();
        breaker.recordSuccess();

        CircuitBreaker.CircuitBreakerMetrics metrics = breaker.getMetrics();
        assertEquals(1, metrics.totalRecoveries());
    }

    @Test
    @DisplayName("Should enforce configuration validation")
    void shouldValidateConfiguration() {
        // Act & Assert
        assertThrows(ConfigurationException.class,
            () -> new CircuitBreaker("service", 0, 60000, 3)); // Invalid threshold

        assertThrows(ConfigurationException.class,
            () -> new CircuitBreaker("service", 5, 0, 3)); // Invalid open duration

        assertThrows(ConfigurationException.class,
            () -> new CircuitBreaker("service", 5, 60000, 0)); // Invalid half-open limit
    }

    @Test
    @DisplayName("Should calculate time in current state")
    void shouldCalculateTimeInCurrentState() throws InterruptedException {
        // Arrange - open circuit and wait
        breaker.recordFailure();
        breaker.recordFailure();
        breaker.recordFailure();
        Thread.sleep(50);

        // Act
        CircuitBreaker.CircuitBreakerMetrics metrics = breaker.getMetrics();

        // Assert
        assertTrue(metrics.getTimeInCurrentStateMs() >= 50);
    }
}
