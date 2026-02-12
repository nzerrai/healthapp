package com.healthapp.adapter.outbound.datasource.pfaf;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PfafRetryStrategy.
 * Story 1.6: PFAF Source Adapter
 */
@DisplayName("PFAF Retry Strategy Tests")
class PfafRetryStrategyTest {

    private PfafRetryStrategy retryStrategy;

    @BeforeEach
    void setUp() {
        retryStrategy = new PfafRetryStrategy();
    }

    @Test
    @DisplayName("Should execute request successfully on first attempt")
    void shouldExecuteSuccessfulRequest() throws PfafApiException {
        // Arrange
        String expected = "success";
        PfafRetryStrategy.RequestSupplier<String> supplier = () -> expected;

        // Act
        String result = retryStrategy.executeWithRetry(supplier);

        // Assert
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Should retry on 429 Too Many Requests")
    void shouldRetryOn429() throws PfafApiException {
        // Arrange
        AtomicInteger attemptCount = new AtomicInteger(0);
        PfafRetryStrategy.RequestSupplier<String> supplier = () -> {
            attemptCount.incrementAndGet();
            if (attemptCount.get() < 2) {
                throw PfafApiException.rateLimitExceeded("/test");
            }
            return "success";
        };

        // Act
        String result = retryStrategy.executeWithRetry(supplier);

        // Assert
        assertEquals("success", result);
        assertEquals(2, attemptCount.get());
    }

    @Test
    @DisplayName("Should retry on 5xx server errors")
    void shouldRetryOn5xxErrors() throws PfafApiException {
        // Arrange
        AtomicInteger attemptCount = new AtomicInteger(0);
        PfafRetryStrategy.RequestSupplier<String> supplier = () -> {
            attemptCount.incrementAndGet();
            if (attemptCount.get() < 2) {
                throw PfafApiException.apiUnavailable("/test", 500, null);
            }
            return "success";
        };

        // Act
        String result = retryStrategy.executeWithRetry(supplier);

        // Assert
        assertEquals("success", result);
        assertEquals(2, attemptCount.get());
    }

    @Test
    @DisplayName("Should throw exception after max retries exhausted")
    void shouldThrowExceptionAfterMaxRetries() {
        // Arrange
        PfafRetryStrategy.RequestSupplier<String> supplier = () -> {
            throw PfafApiException.rateLimitExceeded("/test");
        };

        // Act & Assert
        PfafApiException ex = assertThrows(PfafApiException.class, () -> {
            retryStrategy.executeWithRetry(supplier);
        });

        assertTrue(ex.getMessage().contains("retry attempts exhausted"));
    }

    @Test
    @DisplayName("Should not retry on 4xx client errors (except 429)")
    void shouldNotRetryOn4xxErrors() {
        // Arrange
        AtomicInteger attemptCount = new AtomicInteger(0);
        PfafRetryStrategy.RequestSupplier<String> supplier = () -> {
            attemptCount.incrementAndGet();
            throw PfafApiException.authenticationFailed("/test");
        };

        // Act & Assert
        PfafApiException ex = assertThrows(PfafApiException.class, () -> {
            retryStrategy.executeWithRetry(supplier);
        });

        // Should fail on first attempt without retry
        assertEquals(1, attemptCount.get());
        assertEquals(401, ex.getStatusCode());
    }

    @Test
    @DisplayName("Should handle null supplier gracefully")
    void shouldHandleNullSupplier() {
        // Act & Assert
        assertThrows(Exception.class, () -> {
            retryStrategy.executeWithRetry(null);
        });
    }
}
