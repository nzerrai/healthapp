package com.healthapp.adapter.outbound.datasource.pfaf;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Retry strategy with exponential backoff for PFAF API.
 * Handles 429 (Too Many Requests) and transient errors.
 * Story 1.6: PFAF Source Adapter
 */
@Component
public class PfafRetryStrategy {

    private static final Logger logger = LoggerFactory.getLogger(PfafRetryStrategy.class);

    // Retry configuration
    private static final int MAX_RETRIES = 3;
    private static final long INITIAL_BACKOFF_MS = 1000L;  // 1 second
    private static final double BACKOFF_MULTIPLIER = 2.0;  // Exponential: 1s, 2s, 4s

    /**
     * Execute a request with retry logic and exponential backoff.
     *
     * @param requestSupplier the API request to execute
     * @param <T> the response type
     * @return the response if successful
     * @throws PfafApiException if all retries fail
     */
    public <T> T executeWithRetry(RequestSupplier<T> requestSupplier) throws PfafApiException {
        int attempt = 0;
        PfafApiException lastException = null;

        while (attempt < MAX_RETRIES) {
            try {
                // Attempt the request
                return requestSupplier.get();

            } catch (PfafApiException e) {
                lastException = e;
                attempt++;

                // Check if we should retry
                if (!shouldRetry(e, attempt)) {
                    // If max retries exhausted, break to throw wrapped exception
                    if (attempt >= MAX_RETRIES) {
                        break;
                    }
                    // Otherwise, non-retryable error - throw immediately
                    throw e;
                }

                // Calculate backoff delay
                long backoffMs = calculateBackoff(attempt);

                logger.warn("API request failed (attempt {}/{}): {}. Retrying in {}ms...",
                    attempt, MAX_RETRIES, e.getMessage(), backoffMs);

                try {
                    Thread.sleep(backoffMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new PfafApiException("Retry interrupted", ie);
                }
            }
        }

        // All retries exhausted
        throw new PfafApiException(
            String.format("All %d retry attempts exhausted", MAX_RETRIES),
            lastException
        );
    }

    /**
     * Determine if we should retry based on exception and attempt count.
     */
    private boolean shouldRetry(PfafApiException exception, int attempt) {
        if (attempt >= MAX_RETRIES) {
            return false; // Max retries reached
        }

        Integer statusCode = exception.getStatusCode();
        if (statusCode == null) {
            return true; // Network error, retry
        }

        // Retry on 429 (Rate Limit) and 5xx (Server Errors)
        return statusCode == 429 || (statusCode >= 500 && statusCode < 600);
    }

    /**
     * Calculate exponential backoff delay.
     * Formula: INITIAL_BACKOFF * (MULTIPLIER ^ (attempt - 1))
     * Results: 1s, 2s, 4s for attempts 1, 2, 3
     */
    private long calculateBackoff(int attempt) {
        return (long) (INITIAL_BACKOFF_MS * Math.pow(BACKOFF_MULTIPLIER, attempt - 1));
    }

    /**
     * Functional interface for request supplier.
     */
    @FunctionalInterface
    public interface RequestSupplier<T> {
        T get() throws PfafApiException;
    }
}
