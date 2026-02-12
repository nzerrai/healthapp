package com.healthapp.adapter.outbound.datasource.dukes;

import java.io.IOException;

/**
 * Custom exception for Duke's Phytochemical Database API failures.
 * Provides detailed, actionable error messages.
 * Story 1.6: Duke's Source Adapter
 */
public class DukesApiException extends IOException {

    private final Integer statusCode;
    private final String endpoint;

    public DukesApiException(String message) {
        super(message);
        this.statusCode = null;
        this.endpoint = null;
    }

    public DukesApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = null;
        this.endpoint = null;
    }

    public DukesApiException(String message, Integer statusCode, String endpoint) {
        super(message);
        this.statusCode = statusCode;
        this.endpoint = endpoint;
    }

    public DukesApiException(String message, Integer statusCode, String endpoint, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.endpoint = endpoint;
    }

    /**
     * Exception for rate limit exceeded (429 Too Many Requests).
     */
    public static DukesApiException rateLimitExceeded(String endpoint) {
        return new DukesApiException(
            String.format("Duke's API rate limit (1,000 req/hour) exceeded for endpoint: %s. " +
                "Retrying with exponential backoff.", endpoint),
            429,
            endpoint
        );
    }

    /**
     * Exception for API unavailable (4xx/5xx errors).
     */
    public static DukesApiException apiUnavailable(String endpoint, Integer statusCode, Throwable cause) {
        return new DukesApiException(
            String.format("Duke's API endpoint unavailable: %s (HTTP %d). " +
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
    public static DukesApiException invalidResponse(String endpoint, String reason) {
        return new DukesApiException(
            String.format("Invalid response from Duke's API endpoint: %s. Reason: %s. " +
                "This may indicate API schema changes.", endpoint, reason),
            null,
            endpoint
        );
    }

    /**
     * Exception for authentication failure (invalid API key).
     */
    public static DukesApiException authenticationFailed(String endpoint) {
        return new DukesApiException(
            String.format("Authentication failed for Duke's API endpoint: %s. " +
                "Verify API key in application.yml.",
                endpoint),
            401,
            endpoint
        );
    }

    /**
     * Exception for missing API key configuration.
     */
    public static DukesApiException missingApiKey() {
        return new DukesApiException(
            "Duke's API key not configured. Add 'dukes.api.key' to application.yml."
        );
    }

    /**
     * Exception for network timeout.
     */
    public static DukesApiException timeout(String endpoint, Throwable cause) {
        return new DukesApiException(
            String.format("Timeout connecting to Duke's API endpoint: %s. " +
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
