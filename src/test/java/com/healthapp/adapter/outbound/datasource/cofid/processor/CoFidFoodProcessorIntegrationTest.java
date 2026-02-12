package com.healthapp.adapter.outbound.datasource.cofid.processor;

import com.healthapp.adapter.outbound.datasource.cofid.dto.CoFidFoodResponse;
import com.healthapp.adapter.outbound.datasource.cofid.mapper.CoFidFoodMapper;
import com.healthapp.adapter.outbound.datasource.cofid.mapper.CoFidNutrientMapper;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.model.Nutrient;
import com.healthapp.domain.port.outbound.NutrientRepository;
import com.healthapp.domain.service.DuplicateDetector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Integration tests for CoFID food processor.
 * Story 1.5: CNF & CoFID Adapters - AC#2
 */
class CoFidFoodProcessorIntegrationTest {

    private CoFidFoodProcessor processor;
    private CoFidFoodMapper mapper;
    private CoFidNutrientMapper nutrientMapper;
    private DuplicateDetector duplicateDetector;
    private NutrientRepository nutrientRepository;

    @BeforeEach
    void setUp() {
        nutrientRepository = mock(NutrientRepository.class);
        nutrientMapper = new CoFidNutrientMapper();
        mapper = new CoFidFoodMapper(nutrientRepository, nutrientMapper);
        duplicateDetector = new DuplicateDetector();
        processor = new CoFidFoodProcessor(mapper, duplicateDetector);

        // Setup mock nutrient repository
        when(nutrientRepository.findByInfoodsCode(anyString()))
            .thenAnswer(invocation -> {
                String code = invocation.getArgument(0);
                Nutrient nutrient = new Nutrient();
                nutrient.setInfoodsCode(code);
                nutrient.setName("Test Nutrient " + code);
                return Optional.of(nutrient);
            });
    }

    @Test
    void shouldProcessValidCoFidFood() {
        // When: Processing valid CoFID food
        CoFidFoodResponse cofidFood = new CoFidFoodResponse("CF001", "Apple");
        cofidFood.setEnergyKcal(51.0);
        cofidFood.setProtein(0.3);
        cofidFood.setCarbohydrate(13.3);

        Food food = processor.process(cofidFood);

        // Then: Should return processed food
        assertThat(food).isNotNull();
        assertThat(food.getName()).isEqualTo("Apple");
        assertThat(food.getSource()).isEqualTo("COFID");
    }

    @Test
    void shouldSkipInvalidFoodWithoutEnergy() {
        // When: Processing food without energy
        CoFidFoodResponse cofidFood = new CoFidFoodResponse("CF001", "Water");
        cofidFood.setProtein(0.0);

        Food food = processor.process(cofidFood);

        // Then: Should skip invalid food (return null)
        assertThat(food).isNull();
    }

    @Test
    void shouldSkipNullFood() {
        // When: Processing null food
        Food food = processor.process(null);

        // Then: Should return null
        assertThat(food).isNull();
    }

    @Test
    void shouldHandleEnergyConversion() {
        // When: Processing food with energy in kJ
        CoFidFoodResponse cofidFood = new CoFidFoodResponse("CF001", "Banana");
        cofidFood.setEnergyKj(417.0);  // No kcal, only kJ
        cofidFood.setCarbohydrate(27.0);

        Food food = processor.process(cofidFood);

        // Then: Should convert kJ to kcal
        assertThat(food).isNotNull();
        assertThat(food.getNutrients()).isNotEmpty();
    }

    @Test
    void shouldMapAllCoFidNutrients() {
        // When: Processing food with extensive nutrient data
        CoFidFoodResponse cofidFood = new CoFidFoodResponse("CF003", "Broccoli");
        cofidFood.setEnergyKcal(29.0);
        cofidFood.setProtein(2.8);
        cofidFood.setFat(0.4);
        cofidFood.setCalcium(40.0);
        cofidFood.setIron(0.7);
        cofidFood.setVitaminC(80.0);

        Food food = processor.process(cofidFood);

        // Then: Should have comprehensive nutrient mapping
        assertThat(food.getNutrients()).isNotEmpty();
        assertThat(food.getNutrients().size()).isGreaterThanOrEqualTo(5);  // Energy + macros + minerals/vitamins
    }
}
