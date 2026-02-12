package com.healthapp.adapter.outbound.datasource.dukes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DukesRetryStrategy.
 * Story 1.6: Duke's Source Adapter
 */
@DisplayName("Duke's Retry Strategy Tests")
class DukesRetryStrategyTest {

    private DukesRetryStrategy retryStrategy;

    @BeforeEach
    void setUp() {
        retryStrategy = new DukesRetryStrategy();
    }

    @Test
    @DisplayName("Should execute request successfully on first attempt")
    void shouldExecuteSuccessfulRequest() throws DukesApiException {
        // Arrange
        String expected = "success";
        DukesRetryStrategy.RequestSupplier<String> supplier = () -> expected;

        // Act
        String result = retryStrategy.executeWithRetry(supplier);

        // Assert
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Should retry on 429 Too Many Requests")
    void shouldRetryOn429() throws DukesApiException {
        // Arrange
        AtomicInteger attemptCount = new AtomicInteger(0);
        DukesRetryStrategy.RequestSupplier<String> supplier = () -> {
            attemptCount.incrementAndGet();
            if (attemptCount.get() < 2) {
                throw DukesApiException.rateLimitExceeded("/test");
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
    void shouldRetryOn5xxErrors() throws DukesApiException {
        // Arrange
        AtomicInteger attemptCount = new AtomicInteger(0);
        DukesRetryStrategy.RequestSupplier<String> supplier = () -> {
            attemptCount.incrementAndGet();
            if (attemptCount.get() < 2) {
                throw DukesApiException.apiUnavailable("/test", 500, null);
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
        DukesRetryStrategy.RequestSupplier<String> supplier = () -> {
            throw DukesApiException.rateLimitExceeded("/test");
        };

        // Act & Assert
        DukesApiException ex = assertThrows(DukesApiException.class, () -> {
            retryStrategy.executeWithRetry(supplier);
        });

        assertTrue(ex.getMessage().contains("retry attempts exhausted"));
    }

    @Test
    @DisplayName("Should not retry on 4xx client errors (except 429)")
    void shouldNotRetryOn4xxErrors() {
        // Arrange
        AtomicInteger attemptCount = new AtomicInteger(0);
        DukesRetryStrategy.RequestSupplier<String> supplier = () -> {
            attemptCount.incrementAndGet();
            throw DukesApiException.authenticationFailed("/test");
        };

        // Act & Assert
        DukesApiException ex = assertThrows(DukesApiException.class, () -> {
            retryStrategy.executeWithRetry(supplier);
        });

        // Should fail on first attempt without retry
        assertEquals(1, attemptCount.get());
        assertEquals(401, ex.getStatusCode());
    }
}
