package com.healthapp.adapter.outbound.retry;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for exception classification and remediation hints.
 * AC#4: Custom Exception Hierarchy with Remediation Guidance
 *
 * Story 1.7: Retry Logic & Error Handling - Task 8.4
 */
@DisplayName("Exception Classification & Remediation")
class ExceptionClassificationTest {

    @Test
    @DisplayName("RetryableException should include status code")
    void retryableExceptionShouldIncludeStatusCode() {
        // Arrange & Act
        RetryableException exception = new RetryableException(
            "Rate limit exceeded", null, 429
        );

        // Assert
        assertEquals(429, exception.getStatusCode());
        assertNotNull(exception.getRemediationHint());
        assertTrue(exception.getRemediationHint().contains("Rate limit"));
    }

    @Test
    @DisplayName("RetryableException should provide remediation for connection errors")
    void retryableExceptionConnectionError() {
        // Arrange & Act
        RetryableException exception = new RetryableException(
            "Connection timeout", new RuntimeException(), null
        );

        // Assert
        assertNull(exception.getStatusCode());
        assertNotNull(exception.getRemediationHint());
        assertTrue(exception.getRemediationHint().contains("network connectivity"));
    }

    @Test
    @DisplayName("RetryableException should provide remediation for 5xx errors")
    void retryableException5xxError() {
        // Act & Assert for 500
        RetryableException ex500 = new RetryableException("Server error", null, 500);
        assertTrue(ex500.getRemediationHint().contains("issues") || ex500.getRemediationHint().contains("Retry"));

        // Act & Assert for 503
        RetryableException ex503 = new RetryableException("Service Unavailable", null, 503);
        assertTrue(ex503.getRemediationHint().contains("unavailable") || ex503.getRemediationHint().contains("retry"));
    }

    @Test
    @DisplayName("RetryableException should provide remediation for timeout")
    void retryableExceptionTimeout() {
        // Act
        RetryableException exception = new RetryableException(
            "Request timeout", null, 408
        );

        // Assert
        assertTrue(exception.getRemediationHint().contains("overloaded"));
    }

    @Test
    @DisplayName("PermanentException should indicate non-retryable")
    void permanentExceptionShouldNotRetry() {
        // Arrange & Act
        PermanentException exception = new PermanentException(
            "Authentication failed", null, 401
        );

        // Assert
        assertEquals(401, exception.getStatusCode());
        assertTrue(exception.getMessage().contains("Authentication failed"));
        assertTrue(exception instanceof RuntimeException);
    }

    @Test
    @DisplayName("PermanentException should provide remediation for auth errors")
    void permanentExceptionAuthError() {
        // Act
        PermanentException ex401 = new PermanentException("Auth failed", null, 401);
        PermanentException ex403 = new PermanentException("Forbidden", null, 403);

        // Assert
        assertTrue(ex401.getRemediationHint().contains("credentials"));
        assertTrue(ex403.getRemediationHint().contains("permissions"));
    }

    @Test
    @DisplayName("PermanentException should provide remediation for 404")
    void permanentException404NotFound() {
        // Act
        PermanentException exception = new PermanentException(
            "Resource not found", null, 404
        );

        // Assert
        assertTrue(exception.getRemediationHint().contains("URL"));
    }

    @Test
    @DisplayName("PermanentException should provide remediation for 400")
    void permanentException400BadRequest() {
        // Act
        PermanentException exception = new PermanentException(
            "Bad request", null, 400
        );

        // Assert
        assertTrue(exception.getRemediationHint().contains("parameters"));
    }

    @Test
    @DisplayName("CircuitBreakerOpenException should include service name")
    void circuitBreakerExceptionShouldIncludeServiceName() {
        // Arrange
        long nextRetryMs = System.currentTimeMillis() + 60000;

        // Act
        CircuitBreakerOpenException exception = new CircuitBreakerOpenException(
            "user-service", nextRetryMs
        );

        // Assert
        assertEquals("user-service", exception.getServiceName());
        assertEquals(nextRetryMs, exception.getNextRetryAtMs());
        assertTrue(exception.getMessage().contains("user-service"));
    }

    @Test
    @DisplayName("CircuitBreakerOpenException should calculate time until retry")
    void circuitBreakerExceptionTimeUntilRetry() throws InterruptedException {
        // Arrange
        long nextRetryMs = System.currentTimeMillis() + 100;

        // Act
        CircuitBreakerOpenException exception = new CircuitBreakerOpenException(
            "service", nextRetryMs
        );

        long timeUntil = exception.getTimeUntilRetryMs();

        // Assert
        assertTrue(timeUntil <= 100);
        assertTrue(timeUntil > 0);

        // Wait and verify it decreases
        Thread.sleep(50);
        long timeUntilAfter = exception.getTimeUntilRetryMs();
        assertTrue(timeUntilAfter < timeUntil);
    }

    @Test
    @DisplayName("CircuitBreakerOpenException should provide remediation hint")
    void circuitBreakerExceptionRemediationHint() {
        // Arrange & Act
        CircuitBreakerOpenException exception = new CircuitBreakerOpenException(
            "api-gateway", System.currentTimeMillis() + 60000
        );

        // Assert
        String hint = exception.getRemediationHint();
        assertNotNull(hint);
        assertTrue(hint.contains("api-gateway"));
        assertTrue(hint.contains("Circuit breaker is open"));
    }

    @Test
    @DisplayName("ConfigurationException should indicate configuration issue")
    void configurationExceptionShouldIndicateIssue() {
        // Act
        ConfigurationException exception = new ConfigurationException(
            "Invalid retry count: must be > 0"
        );

        // Assert
        assertTrue(exception.getMessage().contains("Invalid"));
        assertNotNull(exception.getRemediationHint());
        assertTrue(exception.getRemediationHint().contains("configuration"));
    }

    @Test
    @DisplayName("Exception hierarchy should be properly typed")
    void exceptionHierarchyShouldBeProperlyTyped() {
        // Assert - exception inheritance
        assertTrue(new RetryableException("test") instanceof Exception);
        assertTrue(new PermanentException("test") instanceof RuntimeException);
        assertTrue(new CircuitBreakerOpenException("test", 0) instanceof RuntimeException);
        assertTrue(new ConfigurationException("test") instanceof RuntimeException);
    }

    @Test
    @DisplayName("Exceptions should preserve cause chain")
    void exceptionsShouldPreserveCauseChain() {
        // Arrange
        RuntimeException cause = new RuntimeException("Original cause");

        // Act
        RetryableException retryEx = new RetryableException("Wrapped", cause);
        PermanentException permEx = new PermanentException("Wrapped", cause);

        // Assert
        assertEquals(cause, retryEx.getCause());
        assertEquals(cause, permEx.getCause());
    }
}
