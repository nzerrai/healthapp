package com.healthapp.adapter.outbound.retry;

/**
 * Exception for transient failures that can be retried.
 * AC#4: Custom Exception Hierarchy
 *
 * Represents temporary failures like:
 * - HTTP 429 (Too Many Requests / Rate Limited)
 * - HTTP 5xx (Server Errors)
 * - Connection timeouts
 * - Connection resets
 * - Temporary network issues
 *
 * Story 1.7: Retry Logic & Error Handling
 */
public class RetryableException extends Exception {

    private final Integer statusCode;
    private final String remediationHint;

    public RetryableException(String message) {
        this(message, null, null);
    }

    public RetryableException(String message, Throwable cause) {
        this(message, cause, null);
    }

    public RetryableException(String message, Throwable cause, Integer statusCode) {
        super(message, cause);
        this.statusCode = statusCode;
        this.remediationHint = buildRemediationHint(statusCode, message);
    }

    public Integer getStatusCode() {
        return statusCode;
    }

    public String getRemediationHint() {
        return remediationHint;
    }

    private static String buildRemediationHint(Integer statusCode, String message) {
        if (statusCode == null) {
            return "Check network connectivity and ensure the remote service is accessible.";
        }

        return switch (statusCode) {
            case 429 -> "Rate limit exceeded. Wait before retrying or reduce request frequency.";
            case 500, 502, 504 -> "Remote service is experiencing issues. Retry automatically or contact service administrator.";
            case 503 -> "Service temporarily unavailable. Wait and retry - the service may be overloaded or experiencing slow response times.";
            case 408 -> "Request timeout. The service may be overloaded or experiencing slow response times.";
            default -> "Transient error occurred. Automatic retry should resolve the issue.";
        };
    }
}
