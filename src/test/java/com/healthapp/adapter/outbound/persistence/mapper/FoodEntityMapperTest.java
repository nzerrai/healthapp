package com.healthapp.adapter.outbound.persistence.mapper;

import com.healthapp.adapter.outbound.persistence.entity.FoodEntity;
import com.healthapp.domain.model.Food;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

/**
 * Unit tests for FoodEntityMapper
 * Tests the anti-corruption layer between domain and infrastructure
 * Updated for Story 1.3: FoodEntityMapper is now a @Component with dependencies
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class FoodEntityMapperTest {

    @Mock
    private FoodNutrientEntityMapper foodNutrientEntityMapper;

    @Mock
    private FoodPhytochemicalEntityMapper foodPhytochemicalEntityMapper;

    private FoodEntityMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new FoodEntityMapper(foodNutrientEntityMapper, foodPhytochemicalEntityMapper);

        // Mock empty lists for nutrients and phytochemicals (since we're testing without them)
        when(foodNutrientEntityMapper.toEntityList(anyList(), any())).thenReturn(new ArrayList<>());
        when(foodNutrientEntityMapper.toDomainList(anyList())).thenReturn(new ArrayList<>());
        when(foodPhytochemicalEntityMapper.toEntityList(anyList())).thenReturn(new ArrayList<>());
        when(foodPhytochemicalEntityMapper.toDomainList(anyList())).thenReturn(new ArrayList<>());
    }

    @Test
    @DisplayName("Should convert domain Food to FoodEntity successfully")
    void shouldConvertDomainToEntity() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        Map<String, Object> metadata = Map.of("calories", 95, "unit", "g");
        Food domain = new Food(1L, "Apple", "USDA", now, metadata);

        // When
        FoodEntity entity = mapper.toEntity(domain);

        // Then
        assertNotNull(entity);
        assertEquals(1L, entity.getId());
        assertEquals("Apple", entity.getName());
        assertEquals("USDA", entity.getSource());
        assertEquals(now, entity.getExtractionDate());
        assertEquals(metadata, entity.getMetadata());
    }

    @Test
    @DisplayName("Should convert FoodEntity to domain Food successfully")
    void shouldConvertEntityToDomain() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        Map<String, Object> metadata = Map.of("calories", 95, "unit", "g");
        FoodEntity entity = new FoodEntity();
        entity.setId(1L);
        entity.setName("Apple");
        entity.setSource("USDA");
        entity.setExtractionDate(now);
        entity.setMetadata(metadata);

        // When
        Food domain = mapper.toDomain(entity);

        // Then
        assertNotNull(domain);
        assertEquals(1L, domain.getId());
        assertEquals("Apple", domain.getName());
        assertEquals("USDA", domain.getSource());
        assertEquals(now, domain.getExtractionDate());
        assertEquals(metadata, domain.getMetadata());
    }

    @Test
    @DisplayName("Should handle null Food gracefully")
    void shouldHandleNullFood() {
        // When
        FoodEntity entity = mapper.toEntity(null);

        // Then
        assertNull(entity);
    }

    @Test
    @DisplayName("Should handle null FoodEntity gracefully")
    void shouldHandleNullFoodEntity() {
        // When
        Food domain = mapper.toDomain(null);

        // Then
        assertNull(domain);
    }

    @Test
    @DisplayName("Should preserve all properties during round-trip conversion")
    void shouldPreservePropertiesDuringRoundTrip() {
        // Given
        LocalDateTime now = LocalDateTime.now();
        Map<String, Object> metadata = Map.of("source_id", "12345", "version", "2.0");
        Food originalFood = new Food(42L, "Banana", "CIQUAL", now, metadata);

        // When: Convert to entity and back to domain
        FoodEntity entity = mapper.toEntity(originalFood);
        Food reconstructedFood = mapper.toDomain(entity);

        // Then: All properties are preserved
        assertEquals(originalFood.getId(), reconstructedFood.getId());
        assertEquals(originalFood.getName(), reconstructedFood.getName());
        assertEquals(originalFood.getSource(), reconstructedFood.getSource());
        assertEquals(originalFood.getExtractionDate(), reconstructedFood.getExtractionDate());
        assertEquals(originalFood.getMetadata(), reconstructedFood.getMetadata());
    }
}
