package com.healthapp.adapter.outbound.datasource.canadian.exception;

import org.springframework.batch.core.step.skip.SkipPolicy;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Retry policy for food processing batch job.
 * Determines which exceptions should trigger retry attempts.
 * Story 1.5: CNF & CoFID Adapters - AC#2
 */
@Component
public class FoodItemRetryPolicy extends SimpleRetryPolicy {

    private static final int MAX_ATTEMPTS = 3;

    public FoodItemRetryPolicy() {
        super(MAX_ATTEMPTS, buildRetryableExceptions());
    }

    /**
     * Build map of retryable exception types.
     * Retry on transient database and network errors.
     */
    private static Map<Class<? extends Throwable>, Boolean> buildRetryableExceptions() {
        Map<Class<? extends Throwable>, Boolean> retryableExceptions = new HashMap<>();

        // Retry on database connection errors
        retryableExceptions.put(org.springframework.dao.DataAccessException.class, true);

        // Retry on timeout errors
        retryableExceptions.put(java.util.concurrent.TimeoutException.class, true);

        // Don't retry on validation errors
        retryableExceptions.put(IllegalArgumentException.class, false);

        return retryableExceptions;
    }
}
