package com.healthapp.adapter.outbound.retry;

/**
 * Exception for permanent failures that should NOT be retried.
 * AC#4: Custom Exception Hierarchy
 *
 * Represents permanent failures like:
 * - HTTP 401 (Unauthorized - auth token invalid)
 * - HTTP 403 (Forbidden - insufficient permissions)
 * - HTTP 404 (Not Found - resource doesn't exist)
 * - Invalid request data
 * - Malformed responses
 *
 * Story 1.7: Retry Logic & Error Handling
 */
public class PermanentException extends RuntimeException {

    private final Integer statusCode;
    private final String remediationHint;

    public PermanentException(String message) {
        this(message, null, null);
    }

    public PermanentException(String message, Throwable cause) {
        this(message, cause, null);
    }

    public PermanentException(String message, Throwable cause, Integer statusCode) {
        super(message, cause);
        this.statusCode = statusCode;
        this.remediationHint = buildRemediationHint(statusCode);
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public String getRemediationHint() {
        return remediationHint;
    }

    private static String buildRemediationHint(Integer statusCode) {
        if (statusCode == null) {
            return "Check request data and ensure it conforms to API specifications.";
        }

        return switch (statusCode) {
            case 401 -> "Authentication failed. Check API credentials and access tokens.";
            case 403 -> "Access forbidden. Verify that the account has required permissions.";
            case 404 -> "Resource not found. Verify the URL and resource ID are correct.";
            case 400 -> "Bad request. Check request parameters and data format.";
            default -> "Permanent error occurred. Do not retry. Review request and fix the underlying issue.";
        };
    }
}
