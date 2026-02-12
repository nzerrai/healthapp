package com.healthapp.adapter.inbound.rest;

import com.healthapp.AbstractIntegrationTest;
import com.healthapp.adapter.inbound.rest.dto.FoodDto;
import com.healthapp.adapter.inbound.rest.dto.FoodPageDto;
import com.healthapp.adapter.inbound.rest.dto.StatisticsDto;
import com.healthapp.adapter.outbound.persistence.ExtractionStatisticsAdapter;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.FoodRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests for FoodRestController
 * Story 2.4: Extraction Data API
 * CONSOLIDATED: Reuses shared ApplicationContext from AbstractIntegrationTest
 */
@AutoConfigureMockMvc
@DisplayName("FoodRestController Tests")
class FoodRestControllerTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FoodRepository foodRepository;

    @MockBean
    private ExtractionStatisticsAdapter statisticsAdapter;

    private List<Food> mockFoods;

    @BeforeEach
    void setUp() {
        mockFoods = createMockFoods();
    }

    @Test
    @DisplayName("GET /api/v1/foods - should return paginated foods")
    void testGetFoodsReturnsPaginatedData() throws Exception {
        // Arrange
        when(foodRepository.findAll()).thenReturn(mockFoods);

        // Act & Assert
        mockMvc.perform(get("/api/v1/foods")
                .param("limit", "10")
                .param("offset", "0")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.pagination.total", equalTo(mockFoods.size())))
                .andExpect(jsonPath("$.pagination.limit", equalTo(10)))
                .andExpect(jsonPath("$.pagination.offset", equalTo(0)))
                .andExpect(jsonPath("$.pagination.hasMore", anything()));
    }

    @Test
    @DisplayName("GET /api/v1/foods - should filter by source")
    void testGetFoodsFiltersBySource() throws Exception {
        // Arrange
        List<Food> cnfFoods = mockFoods.stream()
                .filter(f -> "CNF".equals(f.getSource()))
                .toList();
        when(foodRepository.findBySource("CNF")).thenReturn(cnfFoods);
        when(foodRepository.findBySource("CNF", 0, 20)).thenReturn(cnfFoods.subList(0, Math.min(20, cnfFoods.size())));

        // Act & Assert
        mockMvc.perform(get("/api/v1/foods")
                .param("source", "CNF")
                .param("limit", "20")
                .param("offset", "0")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.pagination.total", equalTo(cnfFoods.size())));
    }

    @Test
    @DisplayName("GET /api/v1/foods/stats - should return statistics")
    void testGetStatisticsReturnsData() throws Exception {
        // Arrange
        StatisticsDto mockStats = createMockStatistics();
        when(statisticsAdapter.getStatistics()).thenReturn(mockStats);

        // Act & Assert
        mockMvc.perform(get("/api/v1/foods/stats")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalFoods", equalTo(7421)))
                .andExpect(jsonPath("$.foodsBySource.CNF", equalTo(5234)))
                .andExpect(jsonPath("$.qualityMetrics.energyCoverage", equalTo(94)))
                .andExpect(jsonPath("$.qualityMetrics.nutrientCoverage", equalTo(89)))
                .andExpect(jsonPath("$.deduplicationStats.merged", equalTo(156)));
    }

    @Test
    @DisplayName("GET /api/v1/foods - should validate pagination parameters")
    void testGetFoodsValidatesPaginationParameters() throws Exception {
        // Arrange
        when(foodRepository.findAll()).thenReturn(mockFoods);

        // Act & Assert - invalid limit should be normalized to 20
        mockMvc.perform(get("/api/v1/foods")
                .param("limit", "1000")
                .param("offset", "-5")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagination.limit", equalTo(20)))
                .andExpect(jsonPath("$.pagination.offset", equalTo(0)));
    }

    @Test
    @DisplayName("GET /api/v1/foods - should handle empty results")
    void testGetFoodsHandlesEmptyResults() throws Exception {
        // Arrange
        when(foodRepository.findAll()).thenReturn(new ArrayList<>());

        // Act & Assert
        mockMvc.perform(get("/api/v1/foods")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)))
                .andExpect(jsonPath("$.pagination.total", equalTo(0)))
                .andExpect(jsonPath("$.pagination.hasMore", equalTo(false)));
    }

    // Helper methods
    private List<Food> createMockFoods() {
        List<Food> foods = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            Food food = new Food(
                    (long) i + 1,
                    "Food " + (i + 1),
                    i % 2 == 0 ? "CNF" : "COFID",
                    LocalDateTime.now(),
                    null
            );
            foods.add(food);
        }
        return foods;
    }

    private StatisticsDto createMockStatistics() {
        var qualityMetrics = new StatisticsDto.QualityMetrics(94, 89);
        var deduplicationStats = new StatisticsDto.DeduplicationStats(156, 156, 7421);

        return new StatisticsDto(
                7421,
                java.util.Map.of(
                        "CNF", 5234L,
                        "COFID", 2187L,
                        "CIQUAL", 0L,
                        "USDA", 0L,
                        "PFAF", 0L,
                        "DUKE", 0L
                ),
                qualityMetrics,
                deduplicationStats,
                LocalDateTime.now()
        );
    }
}
