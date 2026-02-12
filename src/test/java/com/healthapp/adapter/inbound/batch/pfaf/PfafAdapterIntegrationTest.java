package com.healthapp.adapter.inbound.batch.pfaf;

import com.healthapp.adapter.outbound.datasource.pfaf.PfafApiClient;
import com.healthapp.adapter.outbound.datasource.pfaf.PfafApiException;
import com.healthapp.adapter.outbound.datasource.pfaf.PfafRateLimiter;
import com.healthapp.adapter.outbound.datasource.pfaf.dto.PfafPhytochemicalData;
import com.healthapp.adapter.outbound.datasource.pfaf.dto.PfafPlantResponse;
import com.healthapp.adapter.outbound.datasource.pfaf.dto.PfafSearchResponse;
import com.healthapp.adapter.outbound.datasource.pfaf.mapper.PfafFoodMapper;
import com.healthapp.adapter.outbound.datasource.pfaf.mapper.PfafPhytochemicalMapper;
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
 * Integration tests for PFAF data source adapter.
 * Tests the complete flow: API client → Mapper → Batch processor
 * Story 1.6: PFAF Source Adapter
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PFAF Adapter Integration Tests")
class PfafAdapterIntegrationTest {

    @Mock
    private PhytochemicalRepository phytochemicalRepository;

    @Mock
    private PfafApiClient apiClient;

    private PfafPhytochemicalMapper phytochemicalMapper;
    private PfafFoodMapper foodMapper;
    private PfafItemProcessor processor;

    @BeforeEach
    void setUp() {
        phytochemicalMapper = new PfafPhytochemicalMapper(phytochemicalRepository);
        foodMapper = new PfafFoodMapper(phytochemicalMapper);
        processor = new PfafItemProcessor(foodMapper);
    }

    @Test
    @DisplayName("Should process PFAF plant with valid phytochemicals")
    void shouldProcessValidPfafPlant() throws Exception {
        // Arrange
        PfafPlantResponse plant = createValidPfafPlant();

        // Mock phytochemical repository
        when(phytochemicalRepository.findByCode(any())).thenReturn(java.util.Optional.empty());
        when(phytochemicalRepository.save(any()))
            .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Food result = processor.process(plant);

        // Assert
        assertNotNull(result);
        assertEquals("Stinging Nettle (Urtica dioica)", result.getName());
        assertEquals("PFAF", result.getSource());
        assertEquals(3, result.getPhytochemicals().size());
        assertTrue(result.getMetadata().containsKey("scientific_name"));
    }

    @Test
    @DisplayName("Should skip plant with missing phytochemicals")
    void shouldSkipPlantWithMissingPhytochemicals() throws Exception {
        // Arrange
        PfafPlantResponse plant = new PfafPlantResponse();
        plant.setScientificName("Urtica dioica");
        plant.setCommonName("Stinging Nettle");
        plant.setPhytochemicals(Arrays.asList(
            new PfafPhytochemicalData("Beta-carotene", 5.2, "mg", "antioxidant", "high", null)
        )); // Only 1, needs 3+

        // Act
        Food result = processor.process(plant);

        // Assert
        assertNull(result); // Should be skipped
        assertEquals(1, processor.getSkippedCount());
    }

    @Test
    @DisplayName("Should handle API rate limit gracefully")
    void shouldHandleRateLimitGracefully() throws InterruptedException {
        // Arrange
        PfafRateLimiter rateLimiter = new PfafRateLimiter();
        rateLimiter.reset();

        // Act: Simulate many requests
        for (int i = 0; i < 100; i++) {
            rateLimiter.acquire();
        }

        // Assert
        assertEquals(100, rateLimiter.getCurrentRequestCount());
        assertEquals(900, rateLimiter.getRemainingRequests());
    }

    @Test
    @DisplayName("Should validate botanical names in foods")
    void shouldValidateBotanicalNames() throws Exception {
        // Arrange
        PfafPlantResponse plant = createValidPfafPlant();

        // Act
        Food food = foodMapper.toDomainFood(plant);

        // Assert
        assertTrue(food.getName().contains("Urtica dioica"));
        assertEquals("Urtica dioica", food.getMetadata().get("scientific_name"));
        assertEquals("Stinging Nettle", food.getMetadata().get("common_name"));
    }

    @Test
    @DisplayName("Should batch process multiple plants")
    void shouldBatchProcessMultiplePlants() throws Exception {
        // Arrange
        when(phytochemicalRepository.findByCode(any())).thenReturn(java.util.Optional.empty());
        when(phytochemicalRepository.save(any()))
            .thenAnswer(invocation -> invocation.getArgument(0));

        List<PfafPlantResponse> plants = Arrays.asList(
            createValidPfafPlant(),
            createValidPfafPlant(),
            createInvalidPfafPlant() // Missing phytochemicals
        );

        // Act
        List<Food> results = new ArrayList<>();
        for (PfafPlantResponse plant : plants) {
            Food food = processor.process(plant);
            if (food != null) {
                results.add(food);
            }
        }

        // Assert
        assertEquals(2, results.size()); // 2 valid, 1 skipped
        assertEquals(1, processor.getSkippedCount());
    }

    // Helper methods
    private PfafPlantResponse createValidPfafPlant() {
        PfafPlantResponse plant = new PfafPlantResponse();
        plant.setId(1L);
        plant.setScientificName("Urtica dioica");
        plant.setCommonName("Stinging Nettle");
        plant.setDescription("A medicinal plant");
        plant.setTraditionalUses(Arrays.asList("Tea", "Medicine"));
        plant.setMedicinalProperties(Arrays.asList("Anti-inflammatory", "Diuretic"));
        plant.setPhytochemicals(Arrays.asList(
            new PfafPhytochemicalData("Beta-carotene", 5.2, "mg", "antioxidant", "high", null),
            new PfafPhytochemicalData("Lutein", 2.1, "mg", "antioxidant", "medium", null),
            new PfafPhytochemicalData("Quercetin", 1.5, "mg", "antioxidant", "high", null)
        ));
        return plant;
    }

    private PfafPlantResponse createInvalidPfafPlant() {
        PfafPlantResponse plant = new PfafPlantResponse();
        plant.setScientificName("Invalid species");
        plant.setCommonName("Invalid plant");
        plant.setPhytochemicals(Arrays.asList(
            new PfafPhytochemicalData("Compound1", 1.0, "mg", "unknown", "unknown", null)
        )); // Only 1, needs 3+
        return plant;
    }
}
