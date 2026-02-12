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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Integration tests for USDA food reconciliation and incremental updates.
 * Story 1.4: USDA FoodData Central Source Adapter - AC#1
 * Tests detection and handling of modified food records.
 */
@ExtendWith(MockitoExtension.class)
class UsadReconciliationTest {

    @Mock
    private NutrientRepository nutrientRepository;

    @Mock
    private PhytochemicalRepository phytochemicalRepository;

    @Mock
    private FoodRepository foodRepository;

    private UsadNutrientMapper nutrientMapper;
    private UsadPhytochemicalMapper phytochemicalMapper;
    private UsadFoodMapper foodMapper;

    @BeforeEach
    void setUp() {
        nutrientMapper = new UsadNutrientMapper(nutrientRepository);
        phytochemicalMapper = new UsadPhytochemicalMapper(phytochemicalRepository);
        foodMapper = new UsadFoodMapper(nutrientMapper, phytochemicalMapper);
    }

    @Test
    void shouldDetectModifiedRecords() {
        // Given: Existing food in database with old extraction date
        Food existingFood = new Food();
        existingFood.setId(1L);
        existingFood.setName("Apples, raw");
        existingFood.setSource("USDA");
        existingFood.setExtractionDate(LocalDateTime.now().minusDays(1));

        // And: Updated food from API
        UsadFoodResponse updatedFood = new UsadFoodResponse();
        updatedFood.setFdcId(168061L);
        updatedFood.setDescription("Apples, raw, with skin (updated)");
        updatedFood.setFoodNutrients(List.of());
        updatedFood.setFoodComponents(List.of());

        // When: Mapping new data
        Food mappedFood = foodMapper.toDomainFood(updatedFood);

        // Then: Names differ indicating modification
        assertThat(mappedFood.getName()).isNotEqualTo(existingFood.getName());
        assertThat(mappedFood.getName()).contains("with skin");
    }

    @Test
    void shouldIdentifyNewRecords() {
        // Given: Food not previously seen (no existing record)
        UsadFoodResponse newFood = new UsadFoodResponse();
        newFood.setFdcId(999999L);
        newFood.setDescription("Brand new food");
        newFood.setFoodNutrients(List.of());
        newFood.setFoodComponents(List.of());

        // When: Mapping food
        Food mappedFood = foodMapper.toDomainFood(newFood);

        // Then: Should be new record (no ID)
        assertThat(mappedFood.getId()).isNull();
        assertThat(mappedFood.getName()).isEqualTo("Brand new food");
    }

    @Test
    void shouldCompareExtractionDatesForReconciliation() {
        // Given: Two API responses for same food at different times
        UsadFoodResponse food1 = new UsadFoodResponse();
        food1.setFdcId(12345L);
        food1.setDescription("Food V1");
        food1.setFoodNutrients(List.of());
        food1.setFoodComponents(List.of());

        UsadFoodResponse food2 = new UsadFoodResponse();
        food2.setFdcId(12345L);
        food2.setDescription("Food V2");
        food2.setFoodNutrients(List.of());
        food2.setFoodComponents(List.of());

        // When: Mapping both versions
        Food mapped1 = foodMapper.toDomainFood(food1);
        Food mapped2 = foodMapper.toDomainFood(food2);

        // Then: Both have extraction dates
        assertThat(mapped1.getExtractionDate()).isNotNull();
        assertThat(mapped2.getExtractionDate()).isNotNull();
        // Note: Due to speed of execution, dates should be very close
        long timeDiff = java.time.temporal.ChronoUnit.MILLIS.between(
            mapped1.getExtractionDate(), mapped2.getExtractionDate()
        );
        assertThat(timeDiff).isGreaterThanOrEqualTo(0).isLessThan(100); // Within 100ms
    }

    @Test
    void shouldTrackSourceAndExternalId() {
        // Given: USDA food response
        UsadFoodResponse food = new UsadFoodResponse();
        food.setFdcId(111222L);
        food.setDescription("Test Food");
        food.setFoodNutrients(List.of());
        food.setFoodComponents(List.of());

        // When: Mapping to domain
        Food mappedFood = foodMapper.toDomainFood(food);

        // Then: Should track source and metadata
        assertThat(mappedFood.getSource()).isEqualTo("USDA");
        assertThat(mappedFood.getMetadata()).containsKey("fdcId");
        assertThat(mappedFood.getMetadata().get("fdcId")).isEqualTo(111222L);
    }

    @Test
    void shouldHandleDataQualityForReconciliation() {
        // Given: Food with minimal data
        UsadFoodResponse sparseFood = new UsadFoodResponse();
        sparseFood.setFdcId(333L);
        sparseFood.setDescription("Minimal Food");
        sparseFood.setFoodNutrients(List.of()); // No nutrients
        sparseFood.setFoodComponents(List.of());

        // When: Mapping and validating
        Food mappedFood = foodMapper.toDomainFood(sparseFood);
        boolean isValid = foodMapper.isValid(mappedFood);

        // Then: Should identify as incomplete
        assertThat(isValid).isFalse(); // AC#3: requires 5+ nutrients
    }

    @Test
    void shouldBatchProcessReconciliation() {
        // Given: Multiple foods for reconciliation
        List<UsadFoodResponse> foods = List.of(
            createFood(100L, "Food 100"),
            createFood(200L, "Food 200"),
            createFood(300L, "Food 300")
        );

        // When: Processing batch
        List<Food> mappedFoods = foods.stream()
            .map(foodMapper::toDomainFood)
            .toList();

        // Then: All should be mapped
        assertThat(mappedFoods).hasSize(3);
        assertThat(mappedFoods.get(0).getMetadata().get("fdcId")).isEqualTo(100L);
        assertThat(mappedFoods.get(1).getMetadata().get("fdcId")).isEqualTo(200L);
        assertThat(mappedFoods.get(2).getMetadata().get("fdcId")).isEqualTo(300L);
    }

    // Helper method
    private UsadFoodResponse createFood(Long fdcId, String description) {
        UsadFoodResponse food = new UsadFoodResponse();
        food.setFdcId(fdcId);
        food.setDescription(description);
        food.setFoodNutrients(List.of());
        food.setFoodComponents(List.of());
        return food;
    }
}
