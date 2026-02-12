package com.healthapp.adapter.outbound.datasource.pfaf.mapper;

import com.healthapp.adapter.outbound.datasource.pfaf.dto.PfafPhytochemicalData;
import com.healthapp.adapter.outbound.datasource.pfaf.dto.PfafPlantResponse;
import com.healthapp.domain.model.Food;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for PfafFoodMapper.
 * Story 1.6: PFAF Source Adapter
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PFAF Food Mapper Tests")
class PfafFoodMapperTest {

    @Mock
    private PfafPhytochemicalMapper phytochemicalMapper;

    @InjectMocks
    private PfafFoodMapper mapper;

    @BeforeEach
    void setUp() {
    }

    @Test
    @DisplayName("Should map botanical names to Food with correct display name")
    void shouldMapBotanicalNamesToFood() {
        // Arrange
        PfafPlantResponse plant = new PfafPlantResponse();
        plant.setId(1L);
        plant.setScientificName("Urtica dioica");
        plant.setCommonName("Stinging Nettle");
        plant.setDescription("A common herb");
        plant.setTraditionalUses(Arrays.asList("Tea", "Medicine"));
        plant.setMedicinalProperties(Arrays.asList("Anti-inflammatory", "Diuretic"));
        plant.setPhytochemicals(Arrays.asList(
            new PfafPhytochemicalData("Beta-carotene", 5.2, "mg", "antioxidant", "high", null),
            new PfafPhytochemicalData("Lutein", 2.1, "mg", "antioxidant", "medium", null),
            new PfafPhytochemicalData("Quercetin", 1.5, "mg", "antioxidant", "high", null)
        ));

        // Act
        Food food = mapper.toDomainFood(plant);

        // Assert
        assertNotNull(food);
        assertEquals("Stinging Nettle (Urtica dioica)", food.getName());
        assertEquals("PFAF", food.getSource());
        assertNotNull(food.getExtractionDate());
        assertNotNull(food.getMetadata());
        assertEquals("Urtica dioica", food.getMetadata().get("scientific_name"));
        assertEquals("Stinging Nettle", food.getMetadata().get("common_name"));
        assertTrue(food.getMetadata().containsKey("traditional_uses"));
        assertTrue(food.getMetadata().containsKey("medicinal_properties"));
        assertTrue(food.getMetadata().containsKey("pfaf_id"));
    }

    @Test
    @DisplayName("Should validate plant with all required fields")
    void shouldValidatePlantWithRequiredFields() {
        // Arrange
        PfafPlantResponse plant = new PfafPlantResponse();
        plant.setScientificName("Urtica dioica");
        plant.setCommonName("Stinging Nettle");
        plant.setPhytochemicals(Arrays.asList(
            new PfafPhytochemicalData("Beta-carotene", 5.2, "mg", "antioxidant", "high", null),
            new PfafPhytochemicalData("Lutein", 2.1, "mg", "antioxidant", "medium", null),
            new PfafPhytochemicalData("Quercetin", 1.5, "mg", "antioxidant", "high", null)
        ));

        // Act & Assert
        assertTrue(mapper.isValid(plant));
    }

    @Test
    @DisplayName("Should invalidate plant with missing scientific name")
    void shouldInvalidatePlantWithoutScientificName() {
        // Arrange
        PfafPlantResponse plant = new PfafPlantResponse();
        plant.setCommonName("Stinging Nettle");
        plant.setPhytochemicals(Arrays.asList(
            new PfafPhytochemicalData("Beta-carotene", 5.2, "mg", "antioxidant", "high", null),
            new PfafPhytochemicalData("Lutein", 2.1, "mg", "antioxidant", "medium", null),
            new PfafPhytochemicalData("Quercetin", 1.5, "mg", "antioxidant", "high", null)
        ));

        // Act & Assert
        assertFalse(mapper.isValid(plant));
    }

    @Test
    @DisplayName("Should invalidate plant with fewer than 3 phytochemicals")
    void shouldInvalidatePlantWithFewPhytochemicals() {
        // Arrange
        PfafPlantResponse plant = new PfafPlantResponse();
        plant.setScientificName("Urtica dioica");
        plant.setCommonName("Stinging Nettle");
        plant.setPhytochemicals(Arrays.asList(
            new PfafPhytochemicalData("Beta-carotene", 5.2, "mg", "antioxidant", "high", null),
            new PfafPhytochemicalData("Lutein", 2.1, "mg", "antioxidant", "medium", null)
        ));

        // Act & Assert
        assertFalse(mapper.isValid(plant));
    }

    @Test
    @DisplayName("Should return null when mapping null plant")
    void shouldReturnNullForNullPlant() {
        // Act
        Food food = mapper.toDomainFood(null);

        // Assert
        assertNull(food);
    }

    @Test
    @DisplayName("Should handle null phytochemicals list")
    void shouldHandleNullPhytochemicals() {
        // Arrange
        PfafPlantResponse plant = new PfafPlantResponse();
        plant.setScientificName("Urtica dioica");
        plant.setCommonName("Stinging Nettle");
        plant.setPhytochemicals(null);

        // Act
        Food food = mapper.toDomainFood(plant);

        // Assert
        assertFalse(mapper.isValid(plant)); // Should be invalid due to missing phytochemicals
    }
}
