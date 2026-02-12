package com.healthapp.domain.service;

import com.healthapp.AbstractIntegrationTest;
import com.healthapp.domain.model.ExtractionStats;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.FoodRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Tests for ExtractionStatisticsService
 * Story 2.4: Extraction Data API
 * CONSOLIDATED: Reuses shared ApplicationContext from AbstractIntegrationTest
 */
@DisplayName("ExtractionStatisticsService Tests")
class ExtractionStatisticsServiceTest extends AbstractIntegrationTest {

    @Autowired
    private ExtractionStatisticsService statisticsService;

    @MockBean
    private FoodRepository foodRepository;

    private List<Food> mockFoods;

    @BeforeEach
    void setUp() {
        mockFoods = createMockFoods();
    }

    @Test
    @DisplayName("getExtractionStats - should calculate correct total foods")
    void testGetExtractionStatsCalculatesTotalFoods() {
        // Arrange
        when(foodRepository.findAll()).thenReturn(mockFoods);
        when(foodRepository.count()).thenReturn((long) mockFoods.size());

        // Act
        ExtractionStats stats = statisticsService.getExtractionStats();

        // Assert
        assertEquals(mockFoods.size(), stats.getTotalFoods());
    }

    @Test
    @DisplayName("getExtractionStats - should count foods by source")
    void testGetExtractionStatsCountsFoodsBySource() {
        // Arrange
        when(foodRepository.findAll()).thenReturn(mockFoods);
        when(foodRepository.count()).thenReturn((long) mockFoods.size());

        // Act
        ExtractionStats stats = statisticsService.getExtractionStats();

        // Assert
        assertNotNull(stats.getFoodsBySource());
        assertTrue(stats.getFoodsBySource().containsKey("CNF"));
        assertTrue(stats.getFoodsBySource().containsKey("COFID"));
        assertEquals(2, stats.getFoodsBySource().get("CNF")); // 2 CNF foods in mock data
    }

    @Test
    @DisplayName("getExtractionStats - should include quality metrics")
    void testGetExtractionStatsIncludesQualityMetrics() {
        // Arrange
        when(foodRepository.findAll()).thenReturn(mockFoods);
        when(foodRepository.count()).thenReturn((long) mockFoods.size());

        // Act
        ExtractionStats stats = statisticsService.getExtractionStats();

        // Assert
        assertNotNull(stats.getQualityMetrics());
        assertEquals(94, stats.getQualityMetrics().getEnergyCoverage());
        assertEquals(89, stats.getQualityMetrics().getNutrientCoverage());
    }

    @Test
    @DisplayName("getExtractionStats - should include deduplication stats")
    void testGetExtractionStatsIncludesDeduplicationStats() {
        // Arrange
        when(foodRepository.findAll()).thenReturn(mockFoods);
        when(foodRepository.count()).thenReturn((long) mockFoods.size());

        // Act
        ExtractionStats stats = statisticsService.getExtractionStats();

        // Assert
        assertNotNull(stats.getDeduplicationStats());
        assertEquals(156, stats.getDeduplicationStats().getDuplicatesDetected());
        assertEquals(156, stats.getDeduplicationStats().getMerged());
        assertEquals(mockFoods.size(), stats.getDeduplicationStats().getTotalUnique());
    }

    @Test
    @DisplayName("getExtractionStats - should set last extraction date")
    void testGetExtractionStatsSetsLastExtractionDate() {
        // Arrange
        when(foodRepository.findAll()).thenReturn(mockFoods);
        when(foodRepository.count()).thenReturn((long) mockFoods.size());

        // Act
        LocalDateTime before = LocalDateTime.now();
        ExtractionStats stats = statisticsService.getExtractionStats();
        LocalDateTime after = LocalDateTime.now();

        // Assert
        assertNotNull(stats.getLastExtractionDate());
        assertTrue(stats.getLastExtractionDate().isAfter(before.minusSeconds(1)));
        assertTrue(stats.getLastExtractionDate().isBefore(after.plusSeconds(1)));
    }

    @Test
    @Transactional  // Isolate test in transaction - prevents data leakage from previous tests
    @DisplayName("getExtractionStats - should handle empty food list")
    void testGetExtractionStatsHandlesEmptyFoodList() {
        // Arrange
        when(foodRepository.findAll()).thenReturn(List.of());
        when(foodRepository.count()).thenReturn(0L);

        // Act
        ExtractionStats stats = statisticsService.getExtractionStats();

        // Assert
        assertEquals(0, stats.getTotalFoods());
        assertTrue(stats.getFoodsBySource().isEmpty() || stats.getFoodsBySource().get("CNF") == null);
    }

    // Helper methods
    private List<Food> createMockFoods() {
        return Arrays.asList(
                new Food(1L, "Apple", "CNF", LocalDateTime.now(), null),
                new Food(2L, "Banana", "COFID", LocalDateTime.now(), null),
                new Food(3L, "Carrot", "CNF", LocalDateTime.now(), null),
                new Food(4L, "Spinach", "COFID", LocalDateTime.now(), null)
        );
    }
}
