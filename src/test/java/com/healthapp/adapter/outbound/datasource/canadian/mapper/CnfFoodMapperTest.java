package com.healthapp.adapter.outbound.datasource.canadian.mapper;

import com.healthapp.adapter.outbound.datasource.canadian.dto.CnfFoodResponse;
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
 * Unit tests for CnfFoodMapper.
 * Story 1.5: CNF & CoFID Adapters - AC#1, AC#3
 */
class CnfFoodMapperTest {

    @Mock
    private NutrientRepository nutrientRepository;

    @Mock
    private CnfNutrientMapper nutrientMapper;

    private CnfFoodMapper mapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mapper = new CnfFoodMapper(nutrientRepository, nutrientMapper);
    }

    @Test
    void shouldMapBasicCnfFoodProperties() {
        // When: Converting CNF DTO to domain Food
        CnfFoodResponse cnfFood = new CnfFoodResponse("CNF001", "Milk (2% fat)");
        cnfFood.setEnergyKcal(61.0);
        cnfFood.setProtein(3.2);

        Food food = mapper.toDomainFood(cnfFood);

        // Then: Should map basic properties
        assertThat(food).isNotNull();
        assertThat(food.getName()).isEqualTo("Milk (2% fat)");
        assertThat(food.getSource()).isEqualTo("CNF");
        assertThat(food.getMetadata()).containsEntry("cnfCode", "CNF001");
    }

    @Test
    void shouldMapEnergyValues() {
        // When: CNF food has energy values
        CnfFoodResponse cnfFood = new CnfFoodResponse("CNF001", "Egg");
        cnfFood.setEnergyKcal(155.0);
        cnfFood.setEnergyKj(649.0);

        when(nutrientRepository.findByInfoodsCode("ENERC_KCAL"))
            .thenReturn(createNutrient("ENERC_KCAL"));

        Food food = mapper.toDomainFood(cnfFood);

        // Then: Should map both energy values
        assertThat(food.getNutrients()).anySatisfy(fn ->
            assertThat(fn.getNutrient().getInfoodsCode()).isEqualTo("ENERC_KCAL")
        );
    }

    @Test
    void shouldMapAllMicronutrients() {
        // When: CNF food has complete nutrient data
        CnfFoodResponse cnfFood = new CnfFoodResponse("CNF001", "Orange");
        cnfFood.setEnergyKcal(47.0);
        cnfFood.setProtein(0.9);
        cnfFood.setFat(0.3);
        cnfFood.setCarbohydrate(11.8);
        cnfFood.setFiber(2.4);
        cnfFood.setVitaminA(11.0);
        cnfFood.setVitaminC(53.2);
        cnfFood.setVitaminD(0.0);
        cnfFood.setIron(0.1);
        cnfFood.setCalcium(40.0);

        when(nutrientRepository.findByInfoodsCode(anyString()))
            .thenReturn(createNutrient("TEST"));

        Food food = mapper.toDomainFood(cnfFood);

        // Then: Should map all nutrients
        assertThat(food.getNutrients().size()).isGreaterThanOrEqualTo(10);
    }

    @Test
    void shouldSkipZeroAndNullNutrients() {
        // When: CNF food has zero and null nutrient values
        CnfFoodResponse cnfFood = new CnfFoodResponse("CNF001", "Salt");
        cnfFood.setEnergyKcal(0.0);  // Zero should be skipped
        cnfFood.setVitaminA(null);   // Null should be skipped
        cnfFood.setProtein(0.0);

        Food food = mapper.toDomainFood(cnfFood);

        // Then: Should skip zero and null values
        assertThat(food.getNutrients()).isEmpty();
    }

    @Test
    void shouldValidateFoodWithEnergyAndMacro() {
        // When: Creating valid CNF food
        CnfFoodResponse cnfFood = new CnfFoodResponse("CNF001", "Bread");
        cnfFood.setEnergyKcal(265.0);
        cnfFood.setProtein(8.5);

        when(nutrientRepository.findByInfoodsCode("ENERC_KCAL"))
            .thenReturn(createNutrient("ENERC_KCAL"));
        when(nutrientRepository.findByInfoodsCode("PROT"))
            .thenReturn(createNutrient("PROT"));

        Food food = mapper.toDomainFood(cnfFood);

        // Then: Should be valid (AC#3) - has energy and macronutrient
        assertThat(mapper.isValid(food)).isTrue();
    }

    @Test
    void shouldInvalidateFoodWithoutEnergy() {
        // When: Food missing energy value
        CnfFoodResponse cnfFood = new CnfFoodResponse("CNF001", "Invalid Food");
        cnfFood.setProtein(10.0);  // Has macro but no energy

        when(nutrientRepository.findByInfoodsCode("PROT"))
            .thenReturn(createNutrient("PROT"));

        Food food = mapper.toDomainFood(cnfFood);

        // Then: Should be invalid
        assertThat(mapper.isValid(food)).isFalse();
    }

    @Test
    void shouldInvalidateFoodWithoutMacronutrient() {
        // When: Food has energy but no macronutrients
        CnfFoodResponse cnfFood = new CnfFoodResponse("CNF001", "Water");
        cnfFood.setEnergyKcal(0.0);  // Pure water has ~0 kcal

        when(nutrientRepository.findByInfoodsCode("ENERC_KCAL"))
            .thenReturn(createNutrient("ENERC_KCAL"));

        Food food = mapper.toDomainFood(cnfFood);

        // Then: Should be invalid (no macronutrients)
        assertThat(mapper.isValid(food)).isFalse();
    }

    private Optional<Nutrient> createNutrient(String infoodsCode) {
        Nutrient nutrient = new Nutrient();
        nutrient.setInfoodsCode(infoodsCode);
        nutrient.setName("Test Nutrient");
        return Optional.of(nutrient);
    }
}
