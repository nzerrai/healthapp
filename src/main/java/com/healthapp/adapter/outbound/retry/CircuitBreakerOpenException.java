package com.healthapp.adapter.outbound.retry;

/**
 * Exception thrown when circuit breaker is OPEN.
 * AC#2: Circuit Breaker Pattern Implementation
 *
 * Indicates that the service is currently unavailable and requests are being rejected
 * in a fail-fast manner. This prevents cascading failures.
 *
 * Story 1.7: Retry Logic & Error Handling
 */
public class CircuitBreakerOpenException extends RuntimeException {

    private final String serviceName;
    private final long nextRetryAtMs;

    public CircuitBreakerOpenException(String serviceName, long nextRetryAtMs) {
        super(String.format("Circuit breaker OPEN for service: %s. Next retry in %dms.",
            serviceName, nextRetryAtMs - System.currentTimeMillis()));
        this.serviceName = serviceName;
        this.nextRetryAtMs = nextRetryAtMs;
    }

    public String getServiceName() {
        return serviceName;
    }

    public long getNextRetryAtMs() {
        return nextRetryAtMs;
    }

    public long getTimeUntilRetryMs() {
        return Math.max(0, nextRetryAtMs - System.currentTimeMillis());
    }

    public String getRemediationHint() {
        return String.format(
            "Circuit breaker is open for %s. Retry after %dms or when service recovers.",
            serviceName, getTimeUntilRetryMs()
        );
    }
}
