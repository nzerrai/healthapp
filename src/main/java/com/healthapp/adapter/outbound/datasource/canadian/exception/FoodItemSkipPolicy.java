package com.healthapp.adapter.outbound.datasource.canadian.exception;

import org.springframework.batch.core.step.skip.SkipPolicy;
import org.springframework.stereotype.Component;

/**
 * Skip policy for food processing batch job.
 * Determines which exceptions should cause items to be skipped.
 * Story 1.5: CNF & CoFID Adapters - AC#2
 */
@Component
public class FoodItemSkipPolicy implements SkipPolicy {

    /**
     * Determine if an exception should cause the item to be skipped.
     * Skip on data validation errors and parsing errors.
     * Don't skip on database or system errors.
     *
     * @param t Exception to evaluate
     * @param skipCount Number of previous skip attempts
     * @return true if item should be skipped, false otherwise
     */
    @Override
    public boolean shouldSkip(Throwable t, long skipCount) {
        // Skip validation errors
        if (t instanceof IllegalArgumentException) {
            return true;
        }

        // Skip parsing errors for numeric fields
        if (t instanceof NumberFormatException) {
            return true;
        }

        // Skip missing field errors
        if (t instanceof ArrayIndexOutOfBoundsException) {
            return true;
        }

        // Don't skip database errors or null pointer exceptions
        if (t instanceof NullPointerException) {
            return false;
        }

        // Check root cause
        Throwable cause = t.getCause();
        while (cause != null) {
            if (cause instanceof IllegalArgumentException ||
                cause instanceof NumberFormatException) {
                return true;
            }
            cause = cause.getCause();
        }

        return false;
    }
}
