package com.healthapp.adapter.outbound.retry;

/**
 * Port interface for retry policies.
 * AC#1: Centralized Retry Policy Interface
 *
 * Story 1.7: Retry Logic & Error Handling
 * Allows different retry strategies to be plugged in per adapter.
 */
public interface RetryPolicy {

    /**
     * Execute a request with retry logic.
     * Handles transient failures with configured retry strategy.
     *
     * @param operation the operation to execute
     * @param <T> the result type
     * @return the result of the operation
     * @throws RetryableException if transient failures exhaust retries
     * @throws PermanentException if non-retryable failure occurs
     */
    <T> T execute(RetryableOperation<T> operation) throws RetryableException, PermanentException;

    /**
     * Get retry statistics for monitoring and metrics.
     */
    RetryStatistics getStatistics();

    /**
     * Functional interface for operations that can be retried.
     */
    @FunctionalInterface
    interface RetryableOperation<T> {
        T execute() throws Exception;
    }

    /**
     * Retry statistics for metrics collection.
     */
    record RetryStatistics(
        long totalAttempts,
        long successfulAttempts,
        long failedAttempts,
        long totalRetries,
        long totalTimeMs,
        double averageAttemptsPerSuccess
    ) {}
}
