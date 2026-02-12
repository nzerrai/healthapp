package com.healthapp.adapter.outbound.datasource.dukes.mapper;

import com.healthapp.adapter.outbound.datasource.dukes.dto.DukesCompoundResponse;
import com.healthapp.adapter.outbound.datasource.dukes.dto.PlantAssociation;
import com.healthapp.domain.model.Food;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DukesFoodMapper.
 * Story 1.6: Duke's Source Adapter
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Duke's Food Mapper Tests")
class DukesFoodMapperTest {

    @Mock
    private DukesPhytochemicalMapper phytochemicalMapper;

    @InjectMocks
    private DukesFoodMapper mapper;

    @BeforeEach
    void setUp() {
    }

    @Test
    @DisplayName("Should map compounds to foods grouped by plant")
    void shouldMapCompoundsToFoodsGroupedByPlant() {
        // Arrange
        DukesCompoundResponse compound = new DukesCompoundResponse();
        compound.setId(1L);
        compound.setCompoundName("Quercetin");
        compound.setChemicalFormula("C15H10O7");
        compound.setActivity("Antioxidant");
        compound.setPlants(Arrays.asList(
            new PlantAssociation("Urtica dioica", "Stinging Nettle", 5.2, "mg", null),
            new PlantAssociation("Allium sativum", "Garlic", 3.1, "mg", null),
            new PlantAssociation("Camellia sinensis", "Tea", 2.8, "mg", null)
        ));

        // Act
        List<Food> foods = mapper.toDomainFoods(Arrays.asList(compound));

        // Assert
        assertNotNull(foods);
        assertEquals(3, foods.size()); // One food per plant

        Food firstFood = foods.stream()
            .filter(f -> f.getMetadata().get("scientific_name").equals("Urtica dioica"))
            .findFirst()
            .orElse(null);

        assertNotNull(firstFood);
        assertTrue(firstFood.getName().contains("Stinging Nettle"));
        assertEquals("DUKE", firstFood.getSource());
    }

    @Test
    @DisplayName("Should validate plant with sufficient phytochemicals")
    void shouldValidatePlantWithSufficientPhytochemicals() {
        // Arrange
        Food food = new Food();
        food.setMetadata(java.util.Map.of("scientific_name", "Urtica dioica"));
        food.setPhytochemicals(Arrays.asList(
            new com.healthapp.domain.model.FoodPhytochemical(),
            new com.healthapp.domain.model.FoodPhytochemical(),
            new com.healthapp.domain.model.FoodPhytochemical()
        ));

        // Act & Assert
        assertTrue(mapper.isValid(food));
    }

    @Test
    @DisplayName("Should invalidate plant without scientific name")
    void shouldInvalidatePlantWithoutScientificName() {
        // Arrange
        Food food = new Food();
        food.setMetadata(java.util.Map.of());
        food.setPhytochemicals(Arrays.asList(
            new com.healthapp.domain.model.FoodPhytochemical(),
            new com.healthapp.domain.model.FoodPhytochemical(),
            new com.healthapp.domain.model.FoodPhytochemical()
        ));

        // Act & Assert
        assertFalse(mapper.isValid(food));
    }

    @Test
    @DisplayName("Should invalidate plant with too few phytochemicals")
    void shouldInvalidatePlantWithTooFewPhytochemicals() {
        // Arrange
        Food food = new Food();
        food.setMetadata(java.util.Map.of("scientific_name", "Urtica dioica"));
        food.setPhytochemicals(Arrays.asList(
            new com.healthapp.domain.model.FoodPhytochemical(),
            new com.healthapp.domain.model.FoodPhytochemical()
        ));

        // Act & Assert
        assertFalse(mapper.isValid(food));
    }

    @Test
    @DisplayName("Should handle empty compound list")
    void shouldHandleEmptyCompoundList() {
        // Act
        List<Food> foods = mapper.toDomainFoods(Arrays.asList());

        // Assert
        assertNotNull(foods);
        assertTrue(foods.isEmpty());
    }

    @Test
    @DisplayName("Should handle null compound list")
    void shouldHandleNullCompoundList() {
        // Act
        List<Food> foods = mapper.toDomainFoods(null);

        // Assert
        assertNotNull(foods);
        assertTrue(foods.isEmpty());
    }
}
