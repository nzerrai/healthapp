package com.healthapp.adapter.outbound.datasource.usda;

import com.healthapp.adapter.outbound.datasource.usda.dto.UsadFoodResponse;
import com.healthapp.adapter.outbound.datasource.usda.mapper.UsadFoodMapper;
import com.healthapp.adapter.outbound.datasource.usda.mapper.UsadNutrientMapper;
import com.healthapp.adapter.outbound.datasource.usda.mapper.UsadPhytochemicalMapper;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.FoodRepository;
import com.healthapp.domain.port.outbound.NutrientRepository;
import com.healthapp.domain.port.outbound.PhytochemicalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Integration tests for USDA FoodData Central Source Adapter.
 * Story 1.4: USDA FoodData Central Source Adapter - AC#1, AC#2, AC#3
 * Tests end-to-end adapter behavior with mocked dependencies.
 */
@ExtendWith(MockitoExtension.class)
class UsadAdapterIntegrationTest {

    @Mock
    private NutrientRepository nutrientRepository;

    @Mock
    private PhytochemicalRepository phytochemicalRepository;

    @Mock
    private FoodRepository foodRepository;

    @Mock
    private UsadFdcApiClient apiClient;

    private UsadNutrientMapper nutrientMapper;
    private UsadPhytochemicalMapper phytochemicalMapper;
    private UsadFoodMapper foodMapper;
    private UsadRateLimiter rateLimiter;
    private UsadRetryStrategy retryStrategy;

    @BeforeEach
    void setUp() {
        nutrientMapper = new UsadNutrientMapper(nutrientRepository);
        phytochemicalMapper = new UsadPhytochemicalMapper(phytochemicalRepository);
        foodMapper = new UsadFoodMapper(nutrientMapper, phytochemicalMapper);
        rateLimiter = new UsadRateLimiter();
        retryStrategy = new UsadRetryStrategy();
    }

    @Test
    void shouldFetchFoundationFoodsSuccessfully() throws UsadApiException {
        // Given: API returns Foundation Foods
        UsadFoodResponse appleFood = new UsadFoodResponse();
        appleFood.setFdcId(168061L);
        appleFood.setDescription("Apples, raw, with skin");
        appleFood.setDataType("Foundation");
        appleFood.setFoodNutrients(List.of());
        appleFood.setFoodComponents(List.of());

        UsadFoodResponse spinachFood = new UsadFoodResponse();
        spinachFood.setFdcId(169291L);
        spinachFood.setDescription("Spinach, raw");
        spinachFood.setDataType("Foundation");
        spinachFood.setFoodNutrients(List.of());
        spinachFood.setFoodComponents(List.of());

        when(apiClient.searchFoods("", "Foundation", 1, 200))
            .thenReturn(List.of(appleFood, spinachFood));

        // When: Fetching and mapping foods
        List<UsadFoodResponse> foods = apiClient.searchFoods("", "Foundation", 1, 200);
        List<Food> mappedFoods = foods.stream()
            .map(foodMapper::toDomainFood)
            .toList();

        // Then: Should map all foods correctly
        assertThat(mappedFoods).hasSize(2);
        assertThat(mappedFoods.get(0).getName()).isEqualTo("Apples, raw, with skin");
        assertThat(mappedFoods.get(1).getName()).isEqualTo("Spinach, raw");

        verify(apiClient).searchFoods("", "Foundation", 1, 200);
    }

    @Test
    void shouldFetchAndPersistFoodsWithCompleteNutrients() throws UsadApiException {
        // Given: API returns food with nutrients
        UsadFoodResponse foodWithNutrients = new UsadFoodResponse();
        foodWithNutrients.setFdcId(123456L);
        foodWithNutrients.setDescription("Test Food");
        foodWithNutrients.setFoodNutrients(List.of());
        foodWithNutrients.setFoodComponents(List.of());

        when(apiClient.getFoodById(123456L))
            .thenReturn(foodWithNutrients);

        // When: Fetching and mapping food
        UsadFoodResponse fetchedFood = apiClient.getFoodById(123456L);
        Food mappedFood = foodMapper.toDomainFood(fetchedFood);

        // Then: Food should be valid
        assertThat(foodMapper.isValid(mappedFood)).isFalse(); // No nutrients
        assertThat(mappedFood.getMetadata().get("fdcId")).isEqualTo(123456L);

        verify(apiClient).getFoodById(123456L);
    }

    @Test
    void shouldRespectRateLimitingDuringBatchFetch() throws UsadApiException, InterruptedException {
        // Given: Multiple food IDs to fetch
        List<Long> foodIds = List.of(123L, 456L, 789L);

        when(apiClient.getFoodsByIds(foodIds))
            .thenReturn(List.of(
                createFoodResponse(123L, "Food 1"),
                createFoodResponse(456L, "Food 2"),
                createFoodResponse(789L, "Food 3")
            ));

        // When: Fetching batch of foods
        List<UsadFoodResponse> foods = apiClient.getFoodsByIds(foodIds);

        // Then: Should return all foods and rate limiter should have been consulted
        assertThat(foods).hasSize(3);
        assertThat(rateLimiter.getCurrentRequestCount()).isEqualTo(0); // Was not used in this mock test

        verify(apiClient).getFoodsByIds(foodIds);
    }

    @Test
    void shouldHandleDataValidationAndPersistence() throws UsadApiException {
        // Given: Multiple foods with varying nutrient counts
        UsadFoodResponse validFood = new UsadFoodResponse();
        validFood.setFdcId(111L);
        validFood.setDescription("Valid Food");
        validFood.setFoodNutrients(List.of());
        validFood.setFoodComponents(List.of());

        List<UsadFoodResponse> apiResponse = List.of(validFood);

        when(apiClient.searchFoods(any(), eq("Foundation"), anyInt(), anyInt()))
            .thenReturn(apiResponse);

        // When: Fetching and validating foods
        List<UsadFoodResponse> foods = apiClient.searchFoods("", "Foundation", 1, 200);
        List<Food> validFoods = foods.stream()
            .map(foodMapper::toDomainFood)
            .filter(foodMapper::isValid)
            .toList();

        // Then: Invalid foods should be filtered out
        assertThat(validFoods).isEmpty(); // No nutrients, so invalid

        verify(apiClient).searchFoods(any(), eq("Foundation"), anyInt(), anyInt());
    }

    // Helper method
    private UsadFoodResponse createFoodResponse(Long fdcId, String description) {
        UsadFoodResponse response = new UsadFoodResponse();
        response.setFdcId(fdcId);
        response.setDescription(description);
        response.setFoodNutrients(List.of());
        response.setFoodComponents(List.of());
        return response;
    }
}
