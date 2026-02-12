package com.healthapp.adapter.outbound.retry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Exponential backoff retry policy with jitter.
 * AC#2: Exponential Backoff with Jitter
 *
 * Implements exponential backoff delays: 1s, 2s, 4s, 8s, ...
 * With random jitter (±10%) to prevent thundering herd.
 *
 * Story 1.7: Retry Logic & Error Handling
 */
public class ExponentialBackoffRetryPolicy implements RetryPolicy {

    private static final Logger logger = LoggerFactory.getLogger(ExponentialBackoffRetryPolicy.class);

    private final int maxRetries;
    private final long initialBackoffMs;
    private final double backoffMultiplier;
    private final long maxTotalTimeMs;
    private final double jitterPercent;

    // Metrics
    private final AtomicLong totalAttempts = new AtomicLong(0);
    private final AtomicLong successfulAttempts = new AtomicLong(0);
    private final AtomicLong failedAttempts = new AtomicLong(0);
    private final AtomicLong totalRetries = new AtomicLong(0);
    private final AtomicLong totalTimeMs = new AtomicLong(0);

    private final Random random = new Random();

    /**
     * Create retry policy with defaults:
     * - Max retries: 3
     * - Initial backoff: 1000ms
     * - Backoff multiplier: 2.0
     * - Max total time: 60000ms (1 minute)
     * - Jitter: ±10%
     */
    public ExponentialBackoffRetryPolicy() {
        this(3, 1000L, 2.0, 60000L, 10.0);
    }

    /**
     * Create retry policy with custom configuration.
     */
    public ExponentialBackoffRetryPolicy(int maxRetries, long initialBackoffMs,
                                         double backoffMultiplier, long maxTotalTimeMs,
                                         double jitterPercent) {
        if (maxRetries <= 0) throw new ConfigurationException("maxRetries must be > 0");
        if (initialBackoffMs <= 0) throw new ConfigurationException("initialBackoffMs must be > 0");
        if (backoffMultiplier <= 1.0) throw new ConfigurationException("backoffMultiplier must be > 1.0");
        if (maxTotalTimeMs <= 0) throw new ConfigurationException("maxTotalTimeMs must be > 0");
        if (jitterPercent < 0 || jitterPercent > 50) throw new ConfigurationException("jitterPercent must be 0-50");

        this.maxRetries = maxRetries;
        this.initialBackoffMs = initialBackoffMs;
        this.backoffMultiplier = backoffMultiplier;
        this.maxTotalTimeMs = maxTotalTimeMs;
        this.jitterPercent = jitterPercent;
    }

    @Override
    public <T> T execute(RetryableOperation<T> operation) throws RetryableException, PermanentException, CircuitBreakerOpenException {
        int attempt = 0;
        long startTimeMs = System.currentTimeMillis();
        Exception lastException = null;

        while (attempt < maxRetries) {
            try {
                // Attempt the operation
                T result = operation.execute();
                successfulAttempts.incrementAndGet();
                totalAttempts.incrementAndGet();
                long elapsedMs = System.currentTimeMillis() - startTimeMs;
                totalTimeMs.addAndGet(elapsedMs);
                return result;

            } catch (Exception e) {
                attempt++;
                lastException = e;
                totalAttempts.incrementAndGet();

                // Check if we should retry - throw immediately if not
                if (!shouldRetry(e)) {
                    failedAttempts.incrementAndGet();
                    if (e instanceof RetryableException re) {
                        throw re;
                    } else if (e instanceof CircuitBreakerOpenException cbe) {
                        throw cbe;
                    } else if (e instanceof PermanentException pe) {
                        throw pe;
                    } else {
                        throw new PermanentException("Non-retryable error: " + e.getMessage(), e);
                    }
                }

                // Check if we've exceeded max retries
                if (attempt >= maxRetries) {
                    failedAttempts.incrementAndGet();
                    totalRetries.addAndGet(attempt - 1);
                    throw new RetryableException(
                        String.format("All %d retry attempts exhausted after %dms",
                            maxRetries, System.currentTimeMillis() - startTimeMs),
                        lastException
                    );
                }

                // Check if total time exceeded
                long elapsedMs = System.currentTimeMillis() - startTimeMs;
                if (elapsedMs >= maxTotalTimeMs) {
                    failedAttempts.incrementAndGet();
                    totalRetries.addAndGet(attempt - 1);
                    throw new RetryableException(
                        String.format("Max total time %dms exceeded", maxTotalTimeMs),
                        lastException
                    );
                }

                // Calculate backoff delay with jitter
                long backoffMs = calculateBackoffWithJitter(attempt);

                logger.warn("Operation failed (attempt {}/{}): {}. Retrying in {}ms...",
                    attempt, maxRetries, e.getMessage(), backoffMs);

                try {
                    Thread.sleep(backoffMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    failedAttempts.incrementAndGet();
                    throw new RetryableException("Retry interrupted", ie);
                }
            }
        }

        // Should not reach here, but for safety
        failedAttempts.incrementAndGet();
        throw new RetryableException("Unexpected retry loop termination", lastException);
    }

    @Override
    public RetryStatistics getStatistics() {
        long total = totalAttempts.get();
        double avgAttemptsPerSuccess = successfulAttempts.get() > 0
            ? (double) total / successfulAttempts.get()
            : 0.0;

        return new RetryStatistics(
            total,
            successfulAttempts.get(),
            failedAttempts.get(),
            totalRetries.get(),
            totalTimeMs.get(),
            avgAttemptsPerSuccess
        );
    }

    /**
     * Determine if exception is retryable.
     * By default, all exceptions are retryable unless explicitly non-retryable.
     */
    private boolean shouldRetry(Exception e) {
        // Permanent exceptions should never be retried
        if (e instanceof PermanentException) {
            return false;
        }

        // Circuit breaker exceptions should not be retried
        if (e instanceof CircuitBreakerOpenException) {
            return false;
        }

        // Configuration exceptions should not be retried
        if (e instanceof ConfigurationException) {
            return false;
        }

        // All other exceptions (including RetryableException) should be retried
        return true;
    }

    /**
     * Calculate exponential backoff with random jitter.
     * Formula: backoff = initialBackoff * (multiplier ^ (attempt - 1)) * (1 ± jitter%)
     */
    private long calculateBackoffWithJitter(int attempt) {
        // Base exponential backoff
        long baseBackoffMs = (long) (initialBackoffMs * Math.pow(backoffMultiplier, attempt - 1));

        // Add random jitter (±jitterPercent)
        double jitterFactor = 1.0 + ((random.nextDouble() * 2.0 - 1.0) * (jitterPercent / 100.0));
        long backoffWithJitterMs = (long) (baseBackoffMs * jitterFactor);

        return Math.max(baseBackoffMs / 2, backoffWithJitterMs); // Minimum half of base backoff
    }
}
