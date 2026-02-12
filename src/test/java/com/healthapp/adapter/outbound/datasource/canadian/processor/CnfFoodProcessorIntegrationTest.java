package com.healthapp.adapter.outbound.datasource.canadian.processor;

import com.healthapp.adapter.outbound.datasource.canadian.dto.CnfFoodResponse;
import com.healthapp.adapter.outbound.datasource.canadian.mapper.CnfFoodMapper;
import com.healthapp.adapter.outbound.datasource.canadian.mapper.CnfNutrientMapper;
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
 * Integration tests for CNF food processor.
 * Story 1.5: CNF & CoFID Adapters - AC#2
 */
class CnfFoodProcessorIntegrationTest {

    private CnfFoodProcessor processor;
    private CnfFoodMapper mapper;
    private CnfNutrientMapper nutrientMapper;
    private DuplicateDetector duplicateDetector;
    private NutrientRepository nutrientRepository;

    @BeforeEach
    void setUp() {
        nutrientRepository = mock(NutrientRepository.class);
        nutrientMapper = new CnfNutrientMapper();
        mapper = new CnfFoodMapper(nutrientRepository, nutrientMapper);
        duplicateDetector = new DuplicateDetector();
        processor = new CnfFoodProcessor(mapper, duplicateDetector);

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
    void shouldProcessValidCnfFood() {
        // When: Processing valid CNF food
        CnfFoodResponse cnfFood = new CnfFoodResponse("CNF001", "Apple");
        cnfFood.setEnergyKcal(52.0);
        cnfFood.setProtein(0.3);
        cnfFood.setCarbohydrate(13.8);

        Food food = processor.process(cnfFood);

        // Then: Should return processed food
        assertThat(food).isNotNull();
        assertThat(food.getName()).isEqualTo("Apple");
        assertThat(food.getSource()).isEqualTo("CNF");
    }

    @Test
    void shouldSkipInvalidFoodWithoutEnergy() {
        // When: Processing food without energy
        CnfFoodResponse cnfFood = new CnfFoodResponse("CNF001", "Water");
        cnfFood.setProtein(0.0);

        Food food = processor.process(cnfFood);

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
    void shouldProcessMultipleFoodsSequentially() {
        // When: Processing multiple foods
        CnfFoodResponse food1 = new CnfFoodResponse("CNF001", "Apple");
        food1.setEnergyKcal(52.0);
        food1.setFat(0.2);

        CnfFoodResponse food2 = new CnfFoodResponse("CNF002", "Chicken");
        food2.setEnergyKcal(165.0);
        food2.setProtein(31.0);

        Food processed1 = processor.process(food1);
        Food processed2 = processor.process(food2);

        // Then: Should process both foods
        assertThat(processed1).isNotNull();
        assertThat(processed2).isNotNull();
        assertThat(processed1.getName()).isEqualTo("Apple");
        assertThat(processed2.getName()).isEqualTo("Chicken");
    }

    @Test
    void shouldMapNutrientDataCorrectly() {
        // When: Processing food with full nutrient data
        CnfFoodResponse cnfFood = new CnfFoodResponse("CNF003", "Broccoli");
        cnfFood.setEnergyKcal(34.0);
        cnfFood.setProtein(2.8);
        cnfFood.setFat(0.4);
        cnfFood.setCarbohydrate(7.0);
        cnfFood.setFiber(2.2);

        Food food = processor.process(cnfFood);

        // Then: Should have nutrients mapped
        assertThat(food.getNutrients()).isNotEmpty();
        assertThat(food.getNutrients().size()).isGreaterThanOrEqualTo(4);  // Energy + 3 macros
    }
}
