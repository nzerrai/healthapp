package com.healthapp.adapter.outbound.retry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Circuit breaker state machine for preventing cascading failures.
 * AC#2: Circuit Breaker Pattern Implementation
 *
 * States:
 * - CLOSED: Normal operation, requests are processed
 * - OPEN: Service unavailable, requests are rejected immediately
 * - HALF_OPEN: Testing if service recovered, limited requests allowed
 *
 * Story 1.7: Retry Logic & Error Handling
 */
public class CircuitBreaker {

    private static final Logger logger = LoggerFactory.getLogger(CircuitBreaker.class);

    public enum State {
        CLOSED, OPEN, HALF_OPEN
    }

    private final String serviceName;
    private final int failureThreshold;
    private final long openDurationMs;
    private final int halfOpenRequestLimit;

    // State management
    private final AtomicReference<State> state = new AtomicReference<>(State.CLOSED);
    private final AtomicInteger failureCount = new AtomicInteger(0);
    private final AtomicInteger halfOpenAttempts = new AtomicInteger(0);
    private final AtomicLong lastFailureTimeMs = new AtomicLong(0);
    private final AtomicLong stateChangeTimeMs = new AtomicLong(0);

    // Metrics
    private final AtomicLong openCount = new AtomicLong(0);
    private final AtomicLong recoveryCount = new AtomicLong(0);

    /**
     * Create circuit breaker with defaults:
     * - Failure threshold: 5
     * - Open duration: 60000ms (1 minute)
     * - Half-open request limit: 3
     */
    public CircuitBreaker(String serviceName) {
        this(serviceName, 5, 60000L, 3);
    }

    /**
     * Create circuit breaker with custom configuration.
     */
    public CircuitBreaker(String serviceName, int failureThreshold, long openDurationMs, int halfOpenRequestLimit) {
        if (failureThreshold <= 0) throw new ConfigurationException("failureThreshold must be > 0");
        if (openDurationMs <= 0) throw new ConfigurationException("openDurationMs must be > 0");
        if (halfOpenRequestLimit <= 0) throw new ConfigurationException("halfOpenRequestLimit must be > 0");

        this.serviceName = serviceName;
        this.failureThreshold = failureThreshold;
        this.openDurationMs = openDurationMs;
        this.halfOpenRequestLimit = halfOpenRequestLimit;
        this.stateChangeTimeMs.set(System.currentTimeMillis());
    }

    /**
     * Check if request is allowed to proceed.
     * Throws exception if circuit is OPEN.
     */
    public void checkAllowed() throws CircuitBreakerOpenException {
        State currentState = state.get();

        switch (currentState) {
            case CLOSED:
                // Normal operation
                break;

            case OPEN:
                // Check if recovery window has elapsed
                long timeSinceOpenMs = System.currentTimeMillis() - stateChangeTimeMs.get();
                if (timeSinceOpenMs >= openDurationMs) {
                    // Try to recover
                    transitionToHalfOpen();
                } else {
                    // Still in open period
                    throw new CircuitBreakerOpenException(
                        serviceName,
                        stateChangeTimeMs.get() + openDurationMs
                    );
                }
                break;

            case HALF_OPEN:
                // Allow limited requests
                int attempts = halfOpenAttempts.incrementAndGet();
                if (attempts > halfOpenRequestLimit) {
                    halfOpenAttempts.decrementAndGet();
                    throw new CircuitBreakerOpenException(
                        serviceName,
                        System.currentTimeMillis() + openDurationMs
                    );
                }
                break;
        }
    }

    /**
     * Record successful request.
     */
    public void recordSuccess() {
        State currentState = state.get();

        if (currentState == State.HALF_OPEN) {
            // Recovery successful
            logger.info("Circuit breaker {} recovered. Transitioning HALF_OPEN -> CLOSED", serviceName);
            transitionToClosed();
            recoveryCount.incrementAndGet();
        } else if (currentState == State.CLOSED) {
            // Reset failure count on success in closed state
            failureCount.set(0);
        }
    }

    /**
     * Record failed request.
     */
    public void recordFailure() {
        lastFailureTimeMs.set(System.currentTimeMillis());
        State currentState = state.get();

        switch (currentState) {
            case CLOSED:
                int failures = failureCount.incrementAndGet();
                if (failures >= failureThreshold) {
                    logger.warn("Circuit breaker {} exceeded failure threshold ({}). Opening circuit.",
                        serviceName, failureThreshold);
                    transitionToOpen();
                }
                break;

            case HALF_OPEN:
                // Failure in half-open state returns to open
                logger.warn("Circuit breaker {} failed recovery attempt. Reopening circuit.", serviceName);
                transitionToOpen();
                break;

            case OPEN:
                // Remains open
                break;
        }
    }

    /**
     * Get current circuit state.
     */
    public State getState() {
        return state.get();
    }

    /**
     * Get current metrics.
     */
    public CircuitBreakerMetrics getMetrics() {
        return new CircuitBreakerMetrics(
            serviceName,
            state.get(),
            failureCount.get(),
            halfOpenAttempts.get(),
            openCount.get(),
            recoveryCount.get(),
            lastFailureTimeMs.get(),
            stateChangeTimeMs.get()
        );
    }

    /**
     * Reset circuit to closed state.
     */
    public void reset() {
        logger.info("Resetting circuit breaker {} to CLOSED", serviceName);
        transitionToClosed();
    }

    private void transitionToClosed() {
        state.set(State.CLOSED);
        failureCount.set(0);
        halfOpenAttempts.set(0);
        stateChangeTimeMs.set(System.currentTimeMillis());
    }

    private void transitionToOpen() {
        state.set(State.OPEN);
        halfOpenAttempts.set(0);
        stateChangeTimeMs.set(System.currentTimeMillis());
        openCount.incrementAndGet();
    }

    private void transitionToHalfOpen() {
        logger.info("Circuit breaker {} attempting recovery. Transitioning OPEN -> HALF_OPEN", serviceName);
        state.set(State.HALF_OPEN);
        halfOpenAttempts.set(0);
        stateChangeTimeMs.set(System.currentTimeMillis());
    }

    /**
     * Circuit breaker metrics record.
     */
    public record CircuitBreakerMetrics(
        String serviceName,
        State state,
        int failureCount,
        int halfOpenAttempts,
        long totalOpens,
        long totalRecoveries,
        long lastFailureTimeMs,
        long stateChangeTimeMs
    ) {
        public long getTimeInCurrentStateMs() {
            return System.currentTimeMillis() - stateChangeTimeMs;
        }
    }
}
