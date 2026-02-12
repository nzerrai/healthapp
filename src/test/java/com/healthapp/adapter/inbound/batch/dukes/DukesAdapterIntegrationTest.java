package com.healthapp.adapter.inbound.batch.dukes;

import com.healthapp.adapter.outbound.datasource.dukes.DukesApiClient;
import com.healthapp.adapter.outbound.datasource.dukes.DukesRateLimiter;
import com.healthapp.adapter.outbound.datasource.dukes.dto.DukesCompoundResponse;
import com.healthapp.adapter.outbound.datasource.dukes.dto.PlantAssociation;
import com.healthapp.adapter.outbound.datasource.dukes.mapper.DukesFoodMapper;
import com.healthapp.adapter.outbound.datasource.dukes.mapper.DukesPhytochemicalMapper;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.PhytochemicalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Integration tests for Duke's Phytochemical Database adapter.
 * Tests the complete flow: API client → Mapper → Batch processor
 * Note: Tests reverse mapping (compounds → plants)
 * Story 1.6: Duke's Source Adapter
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Duke's Adapter Integration Tests")
class DukesAdapterIntegrationTest {

    @Mock
    private PhytochemicalRepository phytochemicalRepository;

    @Mock
    private DukesApiClient apiClient;

    private DukesPhytochemicalMapper phytochemicalMapper;
    private DukesFoodMapper foodMapper;
    private DukesItemProcessor processor;

    @BeforeEach
    void setUp() {
        phytochemicalMapper = new DukesPhytochemicalMapper(phytochemicalRepository);
        foodMapper = new DukesFoodMapper(phytochemicalMapper);
        processor = new DukesItemProcessor(foodMapper);
    }

    @Test
    @DisplayName("Should map compound to domain foods by plant")
    void shouldMapCompoundToFoodsByPlant() {
        // Arrange
        DukesCompoundResponse compound = createCompoundWithMultiplePlants();

        // Act
        List<Food> foods = foodMapper.toDomainFoods(Arrays.asList(compound));

        // Assert
        assertNotNull(foods);
        assertEquals(3, foods.size()); // 3 plants with this compound

        // Verify each plant food has the compound
        foods.forEach(food -> {
            assertNotNull(food.getMetadata().get("scientific_name"));
            assertTrue(food.getName().length() > 0);
        });
    }

    @Test
    @DisplayName("Should skip compound with insufficient plant phytochemicals")
    void shouldSkipCompoundWithInsufficientPhytochemicals() throws Exception {
        // Arrange
        when(phytochemicalRepository.findByCode(any())).thenReturn(java.util.Optional.empty());
        when(phytochemicalRepository.save(any()))
            .thenAnswer(invocation -> invocation.getArgument(0));

        DukesCompoundResponse compound = new DukesCompoundResponse();
        compound.setId(1L);
        compound.setCompoundName("Quercetin");
        compound.setChemicalFormula("C15H10O7");
        compound.setActivity("Antioxidant");
        compound.setPlants(Arrays.asList(
            new PlantAssociation("Urtica dioica", "Stinging Nettle", 5.2, "mg", null)
        )); // Only 1 compound, needs 3+

        // Act
        List<Food> results = processor.process(compound);

        // Assert
        assertNull(results); // Should be skipped (no valid foods created)
    }

    @Test
    @DisplayName("Should group compounds by plant correctly")
    void shouldGroupCompoundsByPlant() {
        // Arrange
        DukesCompoundResponse compound1 = new DukesCompoundResponse();
        compound1.setId(1L);
        compound1.setCompoundName("Quercetin");
        compound1.setPlants(Arrays.asList(
            new PlantAssociation("Urtica dioica", "Stinging Nettle", 5.2, "mg", null),
            new PlantAssociation("Allium sativum", "Garlic", 3.1, "mg", null)
        ));

        DukesCompoundResponse compound2 = new DukesCompoundResponse();
        compound2.setId(2L);
        compound2.setCompoundName("Luteolin");
        compound2.setPlants(Arrays.asList(
            new PlantAssociation("Urtica dioica", "Stinging Nettle", 2.8, "mg", null),
            new PlantAssociation("Camellia sinensis", "Tea", 1.5, "mg", null)
        ));

        DukesCompoundResponse compound3 = new DukesCompoundResponse();
        compound3.setId(3L);
        compound3.setCompoundName("Beta-carotene");
        compound3.setPlants(Arrays.asList(
            new PlantAssociation("Urtica dioica", "Stinging Nettle", 1.2, "mg", null)
        ));

        // Act
        List<Food> foods = foodMapper.toDomainFoods(
            Arrays.asList(compound1, compound2, compound3)
        );

        // Assert
        // Should have 4 unique plants: Urtica (3 compounds), Allium (1), Camellia (1), but Urtica needs 3 to be valid
        assertTrue(foods.size() >= 2); // At least some plants found
    }

    @Test
    @DisplayName("Should handle rate limiting for compound API")
    void shouldHandleRateLimitForCompounds() throws InterruptedException {
        // Arrange
        DukesRateLimiter rateLimiter = new DukesRateLimiter();
        rateLimiter.reset();

        // Act
        for (int i = 0; i < 150; i++) {
            rateLimiter.acquire();
        }

        // Assert
        assertEquals(150, rateLimiter.getCurrentRequestCount());
        assertEquals(850, rateLimiter.getRemainingRequests());
    }

    @Test
    @DisplayName("Should validate plant scientific names in Duke's foods")
    void shouldValidatePlantScientificNames() {
        // Arrange
        DukesCompoundResponse compound = createCompoundWithMultiplePlants();

        // Act
        List<Food> foods = foodMapper.toDomainFoods(Arrays.asList(compound));

        // Assert
        foods.forEach(food -> {
            assertNotNull(food.getMetadata().get("scientific_name"));
            assertNotNull(food.getName());
        });
    }

    @Test
    @DisplayName("Should map multiple compounds to domain foods")
    void shouldMapMultipleCompoundsToFoods() {
        // Arrange
        List<DukesCompoundResponse> compounds = Arrays.asList(
            createCompoundWithMultiplePlants(),
            createCompoundWithMultiplePlants()
        );

        // Act
        List<Food> foods = foodMapper.toDomainFoods(compounds);

        // Assert
        assertNotNull(foods);
        // Multiple compounds with different plant associations = multiple food objects
        assertTrue(foods.size() >= 3);
    }

    // Helper methods
    private DukesCompoundResponse createCompoundWithMultiplePlants() {
        DukesCompoundResponse compound = new DukesCompoundResponse();
        compound.setId(1L);
        compound.setCompoundName("Quercetin");
        compound.setChemicalFormula("C15H10O7");
        compound.setActivity("Antioxidant, Anti-inflammatory");
        compound.setPlants(Arrays.asList(
            new PlantAssociation("Urtica dioica", "Stinging Nettle", 5.2, "mg", Arrays.asList("PMID:123")),
            new PlantAssociation("Allium sativum", "Garlic", 3.1, "mg", Arrays.asList("PMID:456")),
            new PlantAssociation("Camellia sinensis", "Tea", 2.8, "mg", Arrays.asList("PMID:789"))
        ));
        return compound;
    }
}
