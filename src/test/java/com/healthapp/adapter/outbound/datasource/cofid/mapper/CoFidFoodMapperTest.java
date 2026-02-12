package com.healthapp.adapter.outbound.datasource.cofid.mapper;

import com.healthapp.adapter.outbound.datasource.cofid.dto.CoFidFoodResponse;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.model.Nutrient;
import com.healthapp.domain.port.outbound.NutrientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Unit tests for CoFidFoodMapper.
 * Story 1.5: CNF & CoFID Adapters - AC#1, AC#3
 */
class CoFidFoodMapperTest {

    @Mock
    private NutrientRepository nutrientRepository;

    @Mock
    private CoFidNutrientMapper nutrientMapper;

    private CoFidFoodMapper mapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mapper = new CoFidFoodMapper(nutrientRepository, nutrientMapper);
    }

    @Test
    void shouldMapBasicCoFidFoodProperties() {
        // When: Converting CoFID DTO to domain Food
        CoFidFoodResponse cofidFood = new CoFidFoodResponse("CF001", "Chicken Breast");
        cofidFood.setEnergyKcal(165.0);
        cofidFood.setProtein(31.0);

        Food food = mapper.toDomainFood(cofidFood);

        // Then: Should map basic properties
        assertThat(food).isNotNull();
        assertThat(food.getName()).isEqualTo("Chicken Breast");
        assertThat(food.getSource()).isEqualTo("COFID");
        assertThat(food.getMetadata()).containsEntry("cofidCode", "CF001");
    }

    @Test
    void shouldMapEnergyFromKcal() {
        // When: CoFID food has energy in kcal
        CoFidFoodResponse cofidFood = new CoFidFoodResponse("CF001", "Apple");
        cofidFood.setEnergyKcal(52.0);

        when(nutrientRepository.findByInfoodsCode("ENERC_KCAL"))
            .thenReturn(createNutrient("ENERC_KCAL"));

        Food food = mapper.toDomainFood(cofidFood);

        // Then: Should include energy nutrient
        assertThat(food.getNutrients()).anySatisfy(fn ->
            assertThat(fn.getNutrient().getInfoodsCode()).isEqualTo("ENERC_KCAL")
        );
    }

    @Test
    void shouldConvertKjToKcal() {
        // When: CoFID food has energy in kJ but not kcal
        CoFidFoodResponse cofidFood = new CoFidFoodResponse("CF001", "Banana");
        cofidFood.setEnergyKj(417.0);  // ~100 kcal

        when(nutrientRepository.findByInfoodsCode("ENERC_KCAL"))
            .thenReturn(createNutrient("ENERC_KCAL"));

        Food food = mapper.toDomainFood(cofidFood);

        // Then: Should convert and include energy nutrient
        assertThat(food.getNutrients()).anySatisfy(fn -> {
            if ("ENERC_KCAL".equals(fn.getNutrient().getInfoodsCode())) {
                assertThat(fn.getValue()).isCloseTo(99.76, org.assertj.core.data.Offset.offset(0.1));
                assertThat(fn.getConfidence()).isEqualTo(0.95);  // Lower confidence for conversion
            }
        });
    }

    @Test
    void shouldMapMacronutrients() {
        // When: Mapping nutrients
        CoFidFoodResponse cofidFood = new CoFidFoodResponse("CF001", "Beef");
        cofidFood.setEnergyKcal(250.0);
        cofidFood.setProtein(26.0);
        cofidFood.setFat(15.0);
        cofidFood.setCarbohydrate(0.0);

        when(nutrientRepository.findByInfoodsCode(anyString()))
            .thenReturn(createNutrient("TEST"));

        Food food = mapper.toDomainFood(cofidFood);

        // Then: Should map macronutrients
        assertThat(food.getNutrients().size()).isGreaterThanOrEqualTo(3);  // Energy + protein + fat
    }

    @Test
    void shouldValidateFoodWithEnergyAndMacronutrients() {
        // When: Creating valid food
        CoFidFoodResponse cofidFood = new CoFidFoodResponse("CF001", "Rice");
        cofidFood.setEnergyKcal(130.0);
        cofidFood.setCarbohydrate(28.0);

        when(nutrientRepository.findByInfoodsCode("ENERC_KCAL"))
            .thenReturn(createNutrient("ENERC_KCAL"));
        when(nutrientRepository.findByInfoodsCode("CHOCDF"))
            .thenReturn(createNutrient("CHOCDF"));

        Food food = mapper.toDomainFood(cofidFood);

        // Then: Should be valid (AC#3) - has energy and macronutrient
        assertThat(mapper.isValid(food)).isTrue();
    }

    @Test
    void shouldInvalidateFoodWithoutEnergy() {
        // When: Food has no energy value
        CoFidFoodResponse cofidFood = new CoFidFoodResponse("CF001", "Water");
        cofidFood.setCarbohydrate(0.0);

        when(nutrientRepository.findByInfoodsCode("CHOCDF"))
            .thenReturn(createNutrient("CHOCDF"));

        Food food = mapper.toDomainFood(cofidFood);

        // Then: Should be invalid (no energy)
        assertThat(mapper.isValid(food)).isFalse();
    }

    @Test
    void shouldInvalidateFoodWithoutMacronutrients() {
        // When: Food has energy but no macronutrients
        CoFidFoodResponse cofidFood = new CoFidFoodResponse("CF001", "Unknown");
        cofidFood.setEnergyKcal(100.0);

        when(nutrientRepository.findByInfoodsCode("ENERC_KCAL"))
            .thenReturn(createNutrient("ENERC_KCAL"));

        Food food = mapper.toDomainFood(cofidFood);

        // Then: Should be invalid
        assertThat(mapper.isValid(food)).isFalse();
    }

    private Optional<Nutrient> createNutrient(String infoodsCode) {
        Nutrient nutrient = new Nutrient();
        nutrient.setInfoodsCode(infoodsCode);
        nutrient.setName("Test Nutrient");
        return Optional.of(nutrient);
    }
}
