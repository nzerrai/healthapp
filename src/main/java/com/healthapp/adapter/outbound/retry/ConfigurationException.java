package com.healthapp.adapter.outbound.retry;

/**
 * Exception for configuration errors in retry policies.
 * AC#4: Custom Exception Hierarchy
 *
 * Indicates invalid or missing configuration like:
 * - Invalid retry policy configuration
 * - Missing required properties
 * - Conflicting settings
 *
 * Story 1.7: Retry Logic & Error Handling
 */
public class ConfigurationException extends RuntimeException {

    public ConfigurationException(String message) {
        super(message);
    }

    public ConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }

    public String getRemediationHint() {
        return "Fix the configuration issue and redeploy the application.";
    }
}
