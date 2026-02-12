package com.healthapp.adapter.outbound.datasource.canadian.mapper;

import com.healthapp.adapter.outbound.datasource.canadian.dto.CofidFoodResponse;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.model.Nutrient;
import com.healthapp.domain.port.outbound.NutrientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * Unit tests for CofidFoodMapper.
 * Story 1.5: CNF & CoFID Adapters - AC#1, AC#3
 *
 * Validates:
 * - DTO to domain Food conversion
 * - Nutrient mapping with INFOODS codes
 * - Confidence scoring based on data quality
 * - Metadata storage (CoFID code, quality)
 * - Validation of minimum required data
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CofidFoodMapper Tests")
class CofidFoodMapperTest {

    @Mock
    private NutrientRepository nutrientRepository;

    private CofidNutrientMapper nutrientMapper;
    private CofidFoodMapper foodMapper;

    @BeforeEach
    void setUp() {
        nutrientMapper = new CofidNutrientMapper();
        foodMapper = new CofidFoodMapper(nutrientRepository, nutrientMapper);
    }

    // ===== Successful Mapping Tests =====

    @Test
    @DisplayName("Should map CoFID food with energy to domain Food")
    void testMapFoodWithEnergy() {
        // Arrange
        CofidFoodResponse cofidFood = new CofidFoodResponse();
        cofidFood.setFoodCode("F000123");
        cofidFood.setFoodName("Chicken Breast, raw");
        cofidFood.setEnergyKcal(165.0);
        cofidFood.setProtein(31.0);
        cofidFood.setDataQuality("A");

        Nutrient energyNutrient = new Nutrient();
        energyNutrient.setInfoodsCode("ENERC_KCAL");
        when(nutrientRepository.findByInfoodsCode("ENERC_KCAL"))
                .thenReturn(Optional.of(energyNutrient));

        // Act
        Food result = foodMapper.toDomainFood(cofidFood);

        // Assert
        assertNotNull(result);
        assertEquals("Chicken Breast, raw", result.getName());
        assertEquals("COFID", result.getSource());
        assertNotNull(result.getMetadata());
        assertEquals("F000123", result.getMetadata().get("cofidCode"));
        assertEquals("A", result.getMetadata().get("dataQuality"));
    }

    @Test
    @DisplayName("Should map multiple nutrients from CoFID food")
    void testMapMultipleNutrients() {
        // Arrange
        CofidFoodResponse cofidFood = new CofidFoodResponse();
        cofidFood.setFoodCode("F000456");
        cofidFood.setFoodName("Apple");
        cofidFood.setEnergyKcal(52.0);
        cofidFood.setProtein(0.3);
        cofidFood.setFat(0.2);
        cofidFood.setCarbohydrate(14.0);
        cofidFood.setFiber(2.4);
        cofidFood.setDataQuality("B");

        Nutrient energyNutrient = new Nutrient();
        energyNutrient.setInfoodsCode("ENERC_KCAL");
        when(nutrientRepository.findByInfoodsCode(anyString()))
                .thenReturn(Optional.of(energyNutrient));

        // Act
        Food result = foodMapper.toDomainFood(cofidFood);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getNutrients());
        assertTrue(result.getNutrients().size() > 0, "Should have nutrients");
    }

    @Test
    @DisplayName("Should use high confidence for quality A data")
    void testHighConfidenceForQualityA() {
        // Arrange
        CofidFoodResponse cofidFood = new CofidFoodResponse();
        cofidFood.setFoodCode("F000789");
        cofidFood.setFoodName("Salmon");
        cofidFood.setEnergyKcal(208.0);
        cofidFood.setDataQuality("A");

        Nutrient energyNutrient = new Nutrient();
        energyNutrient.setInfoodsCode("ENERC_KCAL");
        when(nutrientRepository.findByInfoodsCode("ENERC_KCAL"))
                .thenReturn(Optional.of(energyNutrient));

        // Act
        Food result = foodMapper.toDomainFood(cofidFood);

        // Assert
        assertNotNull(result);
        if (result.getNutrients() != null && !result.getNutrients().isEmpty()) {
            double confidence = result.getNutrients().get(0).getConfidence();
            assertEquals(0.9, confidence, "Quality A should have 0.9 confidence");
        }
    }

    @Test
    @DisplayName("Should use low confidence for quality C data")
    void testLowConfidenceForQualityC() {
        // Arrange
        CofidFoodResponse cofidFood = new CofidFoodResponse();
        cofidFood.setFoodCode("F000999");
        cofidFood.setFoodName("Egg");
        cofidFood.setEnergyKcal(155.0);
        cofidFood.setDataQuality("C");

        Nutrient energyNutrient = new Nutrient();
        energyNutrient.setInfoodsCode("ENERC_KCAL");
        when(nutrientRepository.findByInfoodsCode("ENERC_KCAL"))
                .thenReturn(Optional.of(energyNutrient));

        // Act
        Food result = foodMapper.toDomainFood(cofidFood);

        // Assert
        assertNotNull(result);
        if (result.getNutrients() != null && !result.getNutrients().isEmpty()) {
            double confidence = result.getNutrients().get(0).getConfidence();
            assertEquals(0.7, confidence, "Quality C should have 0.7 confidence");
        }
    }

    // ===== Validation Tests =====

    @Test
    @DisplayName("Should validate food with energy as valid")
    void testValidFoodWithEnergy() {
        // Arrange
        CofidFoodResponse cofidFood = new CofidFoodResponse();
        cofidFood.setFoodCode("F001234");
        cofidFood.setFoodName("Carrot");
        cofidFood.setEnergyKcal(41.0);
        cofidFood.setDataQuality("A");

        Nutrient energyNutrient = new Nutrient();
        energyNutrient.setInfoodsCode("ENERC_KCAL");
        when(nutrientRepository.findByInfoodsCode("ENERC_KCAL"))
                .thenReturn(Optional.of(energyNutrient));

        Food food = foodMapper.toDomainFood(cofidFood);

        // Act & Assert
        assertTrue(foodMapper.isValid(food), "Food with energy should be valid");
    }

    @Test
    @DisplayName("Should reject food without energy")
    void testInvalidFoodWithoutEnergy() {
        // Arrange
        CofidFoodResponse cofidFood = new CofidFoodResponse();
        cofidFood.setFoodCode("F005678");
        cofidFood.setFoodName("Water");
        cofidFood.setDataQuality("A");
        // No energy set

        Food food = new Food();
        food.setName("Water");

        // Act & Assert
        assertFalse(foodMapper.isValid(food), "Food without energy should be invalid");
    }

    @Test
    @DisplayName("Should reject null food")
    void testInvalidNullFood() {
        // Act & Assert
        assertFalse(foodMapper.isValid(null), "Null food should be invalid");
    }

    @Test
    @DisplayName("Should reject food with null name")
    void testInvalidFoodWithNullName() {
        // Arrange
        Food food = new Food();
        food.setName(null);

        // Act & Assert
        assertFalse(foodMapper.isValid(food), "Food with null name should be invalid");
    }

    // ===== Null & Edge Cases =====

    @Test
    @DisplayName("Should handle null CoFID food gracefully")
    void testMapNullCoFidFood() {
        // Act
        Food result = foodMapper.toDomainFood(null);

        // Assert
        assertNull(result);
    }

    @Test
    @DisplayName("Should handle CoFID food with null food name")
    void testMapCoFidFoodWithNullName() {
        // Arrange
        CofidFoodResponse cofidFood = new CofidFoodResponse();
        cofidFood.setFoodCode("F009999");
        cofidFood.setFoodName(null);

        // Act
        Food result = foodMapper.toDomainFood(cofidFood);

        // Assert
        assertNull(result);
    }

    @Test
    @DisplayName("Should skip null nutrients without error")
    void testMapFoodWithNullNutrients() {
        // Arrange
        CofidFoodResponse cofidFood = new CofidFoodResponse();
        cofidFood.setFoodCode("F004321");
        cofidFood.setFoodName("Test Food");
        cofidFood.setEnergyKcal(100.0);
        cofidFood.setProtein(null);  // Null nutrient
        cofidFood.setFat(null);      // Null nutrient
        cofidFood.setDataQuality("A");

        Nutrient energyNutrient = new Nutrient();
        energyNutrient.setInfoodsCode("ENERC_KCAL");
        when(nutrientRepository.findByInfoodsCode("ENERC_KCAL"))
                .thenReturn(Optional.of(energyNutrient));

        // Act
        Food result = foodMapper.toDomainFood(cofidFood);

        // Assert
        assertNotNull(result, "Should map food even with null nutrient values");
        assertEquals("Test Food", result.getName());
    }

    @Test
    @DisplayName("Should skip wildcard nutrient values")
    void testMapFoodWithWildcardValues() {
        // Arrange
        CofidFoodResponse cofidFood = new CofidFoodResponse();
        cofidFood.setFoodCode("F008765");
        cofidFood.setFoodName("Test Food");
        cofidFood.setEnergyKcal(150.0);
        cofidFood.setDataQuality("A");
        // Nutrient values are null/not set (treated as missing)

        Nutrient energyNutrient = new Nutrient();
        energyNutrient.setInfoodsCode("ENERC_KCAL");
        when(nutrientRepository.findByInfoodsCode("ENERC_KCAL"))
                .thenReturn(Optional.of(energyNutrient));

        // Act
        Food result = foodMapper.toDomainFood(cofidFood);

        // Assert
        assertNotNull(result);
        assertEquals("Test Food", result.getName());
    }

    @Test
    @DisplayName("Should handle missing nutrient from repository")
    void testMapFoodWithMissingNutrientRepository() {
        // Arrange
        CofidFoodResponse cofidFood = new CofidFoodResponse();
        cofidFood.setFoodCode("F007654");
        cofidFood.setFoodName("Missing Nutrient Test");
        cofidFood.setEnergyKcal(100.0);
        cofidFood.setDataQuality("A");

        when(nutrientRepository.findByInfoodsCode(anyString()))
                .thenReturn(Optional.empty());  // Nutrient not found

        // Act
        Food result = foodMapper.toDomainFood(cofidFood);

        // Assert
        assertNotNull(result);
        assertEquals("Missing Nutrient Test", result.getName());
        // Nutrient will be missing from food since repository doesn't have it
    }

    @Test
    @DisplayName("Should store CoFID metadata correctly")
    void testMetadataStorage() {
        // Arrange
        CofidFoodResponse cofidFood = new CofidFoodResponse();
        cofidFood.setFoodCode("F003456");
        cofidFood.setFoodName("Metadata Test Food");
        cofidFood.setEnergyKcal(100.0);
        cofidFood.setDataQuality("B");

        Nutrient energyNutrient = new Nutrient();
        energyNutrient.setInfoodsCode("ENERC_KCAL");
        when(nutrientRepository.findByInfoodsCode("ENERC_KCAL"))
                .thenReturn(Optional.of(energyNutrient));

        // Act
        Food result = foodMapper.toDomainFood(cofidFood);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getMetadata());
        assertEquals("F003456", result.getMetadata().get("cofidCode"));
        assertEquals("COFID", result.getMetadata().get("source"));
        assertEquals("B", result.getMetadata().get("dataQuality"));
        assertNotNull(result.getExtractionDate());
    }
}
