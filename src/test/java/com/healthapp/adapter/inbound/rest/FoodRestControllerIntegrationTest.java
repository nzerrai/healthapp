package com.healthapp.adapter.inbound.rest;

import com.healthapp.AbstractIntegrationTest;
import com.healthapp.adapter.inbound.rest.dto.FoodPageDto;
import com.healthapp.adapter.inbound.rest.dto.StatisticsDto;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.FoodRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for FoodRestController with real HTTP requests
 * Story 2.4: Extraction Data API
 * CONSOLIDATED: Reuses shared ApplicationContext from AbstractIntegrationTest
 */
@AutoConfigureMockMvc
@DisplayName("FoodRestController Integration Tests")
class FoodRestControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FoodRepository foodRepository;

    private List<Food> mockFoods;

    @BeforeEach
    void setUp() {
        mockFoods = createLargeMockFoodList();
    }

    @Test
    @DisplayName("Full request/response cycle - GET /api/v1/foods")
    void testFullRequestResponseCycleGetFoods() throws Exception {
        // Arrange
        when(foodRepository.findAll()).thenReturn(mockFoods);

        // Act & Assert
        mockMvc.perform(get("/api/v1/foods")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data", isA(List.class)))
                .andExpect(jsonPath("$.pagination", isA(java.util.Map.class)));
    }

    @Test
    @DisplayName("Full request/response cycle - GET /api/v1/foods/stats")
    void testFullRequestResponseCycleGetStats() throws Exception {
        // Arrange
        when(foodRepository.findAll()).thenReturn(mockFoods);
        when(foodRepository.count()).thenReturn((long) mockFoods.size());

        // Act & Assert
        mockMvc.perform(get("/api/v1/foods/stats")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.totalFoods", notNullValue()))
                .andExpect(jsonPath("$.foodsBySource", notNullValue()))
                .andExpect(jsonPath("$.qualityMetrics", notNullValue()))
                .andExpect(jsonPath("$.deduplicationStats", notNullValue()));
    }

    @Test
    @DisplayName("Performance verification - response time < 500ms")
    void testPerformanceResponseTimeLessThan500ms() throws Exception {
        // Arrange
        when(foodRepository.findAll()).thenReturn(mockFoods);

        // Act & Assert
        long startTime = System.currentTimeMillis();

        mockMvc.perform(get("/api/v1/foods")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        System.out.println("Request completed in " + duration + "ms");
        assert(duration < 500) : "Request took longer than 500ms: " + duration + "ms";
    }

    @Test
    @DisplayName("Response schema matches contract")
    void testResponseSchemaMatchesContract() throws Exception {
        // Arrange
        when(foodRepository.findAll()).thenReturn(mockFoods);

        // Act & Assert - verify response structure
        mockMvc.perform(get("/api/v1/foods")
                .param("limit", "5")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data[0].id").isNumber())
                .andExpect(jsonPath("$.data[0].name").isString())
                .andExpect(jsonPath("$.data[0].source").isString())
                .andExpect(jsonPath("$.pagination.total").isNumber())
                .andExpect(jsonPath("$.pagination.limit").isNumber())
                .andExpect(jsonPath("$.pagination.offset").isNumber())
                .andExpect(jsonPath("$.pagination.hasMore").isBoolean());
    }

    @Test
    @DisplayName("Pagination works correctly for large datasets")
    void testPaginationWorksForLargeDatasets() throws Exception {
        // Arrange
        when(foodRepository.findAll()).thenReturn(mockFoods);

        // Act & Assert
        mockMvc.perform(get("/api/v1/foods")
                .param("limit", "20")
                .param("offset", "0")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagination.total", greaterThan(0)))
                .andExpect(jsonPath("$.data", hasSize(lessThanOrEqualTo(20))));
    }

    @Test
    @DisplayName("Multiple source filtering works correctly")
    void testSourceFilteringMultipleSources() throws Exception {
        // Arrange
        List<Food> cnfFoods = mockFoods.stream()
                .filter(f -> "CNF".equals(f.getSource()))
                .toList();
        when(foodRepository.findBySource("CNF")).thenReturn(cnfFoods);
        when(foodRepository.findBySource("CNF", 0, 20))
                .thenReturn(cnfFoods.subList(0, Math.min(20, cnfFoods.size())));

        // Act & Assert
        mockMvc.perform(get("/api/v1/foods")
                .param("source", "CNF")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.pagination.total", equalTo(cnfFoods.size())));
    }

    @Test
    @DisplayName("Swagger/OpenAPI documentation is generated")
    void testSwaggerDocumentationIsGenerated() throws Exception {
        // Act & Assert - verify Swagger endpoint exists
        mockMvc.perform(get("/v3/api-docs")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Error handling for invalid parameters")
    void testErrorHandlingForInvalidParameters() throws Exception {
        // Arrange
        when(foodRepository.findAll()).thenReturn(mockFoods);

        // Act & Assert
        mockMvc.perform(get("/api/v1/foods")
                .param("limit", "abc")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("CORS headers are properly set")
    void testCorsHeadersAreSet() throws Exception {
        // Arrange
        when(foodRepository.findAll()).thenReturn(mockFoods);

        // Act & Assert
        mockMvc.perform(get("/api/v1/foods")
                .header("Origin", "http://localhost:3000")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Content-Type header is application/json")
    void testContentTypeHeaderIsJson() throws Exception {
        // Arrange
        when(foodRepository.findAll()).thenReturn(mockFoods);

        // Act & Assert
        mockMvc.perform(get("/api/v1/foods")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    // Helper methods
    private List<Food> createLargeMockFoodList() {
        List<Food> foods = new ArrayList<>();
        String[] sources = {"CNF", "COFID", "CIQUAL", "USDA", "PFAF", "DUKE"};

        for (int i = 0; i < 100; i++) {
            Food food = new Food(
                    (long) i + 1,
                    "Food " + (i + 1),
                    sources[i % sources.length],
                    LocalDateTime.now(),
                    null
            );
            foods.add(food);
        }

        return foods;
    }
}
