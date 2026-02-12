package com.healthapp.adapter.outbound.datasource.dukes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DukesRateLimiter.
 * Story 1.6: Duke's Source Adapter
 */
@DisplayName("Duke's Rate Limiter Tests")
class DukesRateLimiterTest {

    private DukesRateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        rateLimiter = new DukesRateLimiter();
        rateLimiter.reset();
    }

    @Test
    @DisplayName("Should allow requests within rate limit")
    void shouldAllowRequestsWithinLimit() throws InterruptedException {
        // Act & Assert
        for (int i = 0; i < 100; i++) {
            rateLimiter.acquire();
        }
        assertEquals(100, rateLimiter.getCurrentRequestCount());
    }

    @Test
    @DisplayName("Should return remaining requests correctly")
    void shouldReturnRemainingRequests() throws InterruptedException {
        // Arrange
        rateLimiter.acquire();
        rateLimiter.acquire();

        // Act
        int remaining = rateLimiter.getRemainingRequests();

        // Assert
        assertEquals(998, remaining); // 1000 - 2
    }

    @Test
    @DisplayName("Should reset rate limiter")
    void shouldResetRateLimiter() throws InterruptedException {
        // Arrange
        rateLimiter.acquire();
        rateLimiter.acquire();
        assertEquals(2, rateLimiter.getCurrentRequestCount());

        // Act
        rateLimiter.reset();

        // Assert
        assertEquals(0, rateLimiter.getCurrentRequestCount());
    }

    @Test
    @DisplayName("Should support tryAcquire without blocking")
    void shouldSupportTryAcquireNonBlocking() {
        // Act & Assert
        assertTrue(rateLimiter.tryAcquire());
        assertTrue(rateLimiter.tryAcquire());
    }

    @Test
    @DisplayName("Should track time until reset")
    void shouldTrackTimeUntilReset() throws InterruptedException {
        // Act
        long timeUntilReset = rateLimiter.getTimeUntilReset();

        // Assert
        assertTrue(timeUntilReset > 0);
        assertTrue(timeUntilReset <= 3600000); // 1 hour in milliseconds
    }
}
