package com.healthapp.adapter.outbound.datasource.pfaf;

import java.io.IOException;

/**
 * Custom exception for PFAF API failures.
 * Provides detailed, actionable error messages.
 * Story 1.6: PFAF Source Adapter
 */
public class PfafApiException extends IOException {

    private final Integer statusCode;
    private final String endpoint;

    public PfafApiException(String message) {
        super(message);
        this.statusCode = null;
        this.endpoint = null;
    }

    public PfafApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = null;
        this.endpoint = null;
    }

    public PfafApiException(String message, Integer statusCode, String endpoint) {
        super(message);
        this.statusCode = statusCode;
        this.endpoint = endpoint;
    }

    public PfafApiException(String message, Integer statusCode, String endpoint, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.endpoint = endpoint;
    }

    /**
     * Exception for rate limit exceeded (429 Too Many Requests).
     */
    public static PfafApiException rateLimitExceeded(String endpoint) {
        return new PfafApiException(
            String.format("PFAF API rate limit (1,000 req/hour) exceeded for endpoint: %s. " +
                "Retrying with exponential backoff.", endpoint),
            429,
            endpoint
        );
    }

    /**
     * Exception for API unavailable (4xx/5xx errors).
     */
    public static PfafApiException apiUnavailable(String endpoint, Integer statusCode, Throwable cause) {
        return new PfafApiException(
            String.format("PFAF API endpoint unavailable: %s (HTTP %d). " +
                "Check API status or verify API key configuration.",
                endpoint, statusCode),
            statusCode,
            endpoint,
            cause
        );
    }

    /**
     * Exception for invalid API response (malformed JSON, missing fields).
     */
    public static PfafApiException invalidResponse(String endpoint, String reason) {
        return new PfafApiException(
            String.format("Invalid response from PFAF API endpoint: %s. Reason: %s. " +
                "This may indicate API schema changes.", endpoint, reason),
            null,
            endpoint
        );
    }

    /**
     * Exception for authentication failure (invalid API key).
     */
    public static PfafApiException authenticationFailed(String endpoint) {
        return new PfafApiException(
            String.format("Authentication failed for PFAF API endpoint: %s. " +
                "Verify API key in application.yml.",
                endpoint),
            401,
            endpoint
        );
    }

    /**
     * Exception for missing API key configuration.
     */
    public static PfafApiException missingApiKey() {
        return new PfafApiException(
            "PFAF API key not configured. Add 'pfaf.api.key' to application.yml."
        );
    }

    /**
     * Exception for network timeout.
     */
    public static PfafApiException timeout(String endpoint, Throwable cause) {
        return new PfafApiException(
            String.format("Timeout connecting to PFAF API endpoint: %s. " +
                "Check network connectivity or increase timeout configuration.", endpoint),
            null,
            endpoint,
            cause
        );
    }

    // Getters
    public Integer getStatusCode() {
        return statusCode;
    }

    public String getEndpoint() {
        return endpoint;
    }
}
