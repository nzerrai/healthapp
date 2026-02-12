package com.healthapp.adapter.outbound.datasource.usda;

import java.io.IOException;

/**
 * Custom exception for USDA FoodData Central API failures.
 * Provides detailed, actionable error messages.
 * Story 1.4: USDA FoodData Central Source Adapter
 */
public class UsadApiException extends IOException {

    private final Integer statusCode;
    private final String endpoint;

    public UsadApiException(String message) {
        super(message);
        this.statusCode = null;
        this.endpoint = null;
    }

    public UsadApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = null;
        this.endpoint = null;
    }

    public UsadApiException(String message, Integer statusCode, String endpoint) {
        super(message);
        this.statusCode = statusCode;
        this.endpoint = endpoint;
    }

    public UsadApiException(String message, Integer statusCode, String endpoint, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.endpoint = endpoint;
    }

    /**
     * Exception for rate limit exceeded (429 Too Many Requests).
     */
    public static UsadApiException rateLimitExceeded(String endpoint) {
        return new UsadApiException(
            String.format("USDA API rate limit (1,000 req/hour) exceeded for endpoint: %s. " +
                "Retrying with exponential backoff. " +
                "If limit persists, contact FDC at https://fdc.nal.usda.gov/", endpoint),
            429,
            endpoint
        );
    }

    /**
     * Exception for API unavailable (4xx/5xx errors).
     */
    public static UsadApiException apiUnavailable(String endpoint, Integer statusCode, Throwable cause) {
        return new UsadApiException(
            String.format("USDA API endpoint unavailable: %s (HTTP %d). " +
                "Check API status at https://fdc.nal.usda.gov/ or verify API key.",
                endpoint, statusCode),
            statusCode,
            endpoint,
            cause
        );
    }

    /**
     * Exception for invalid API response (malformed JSON, missing fields).
     */
    public static UsadApiException invalidResponse(String endpoint, String reason) {
        return new UsadApiException(
            String.format("Invalid response from USDA API endpoint: %s. Reason: %s. " +
                "This may indicate API schema changes.", endpoint, reason),
            null,
            endpoint
        );
    }

    /**
     * Exception for authentication failure (invalid API key).
     */
    public static UsadApiException authenticationFailed(String endpoint) {
        return new UsadApiException(
            String.format("Authentication failed for USDA API endpoint: %s. " +
                "Verify API key in application.yml. Sign up at https://fdc.nal.usda.gov/api-key-signup/",
                endpoint),
            401,
            endpoint
        );
    }

    /**
     * Exception for missing API key configuration.
     */
    public static UsadApiException missingApiKey() {
        return new UsadApiException(
            "USDA API key not configured. Add 'usda.api.key' to application.yml. " +
            "Sign up at https://fdc.nal.usda.gov/api-key-signup/"
        );
    }

    /**
     * Exception for network timeout.
     */
    public static UsadApiException timeout(String endpoint, Throwable cause) {
        return new UsadApiException(
            String.format("Timeout connecting to USDA API endpoint: %s. " +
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
