package com.healthapp.adapter.outbound.persistence.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for FoodNutrientEntity JPA entity.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 */
@DisplayName("FoodNutrientEntity JPA Entity Tests")
class FoodNutrientEntityTest {

    private FoodEntity food;
    private NutrientEntity nutrient;

    @BeforeEach
    void setUp() {
        // Create a mock FoodEntity
        food = new FoodEntity();
        food.setId(1L);
        food.setName("Pomme");
        food.setSource("CIQUAL");
        food.setExtractionDate(LocalDateTime.now());

        // Create a mock NutrientEntity
        nutrient = new NutrientEntity();
        nutrient.setId(1L);
        nutrient.setName("Protéines");
        nutrient.setUnit("g");
        nutrient.setInfoodsCode("PROT");
        nutrient.setCreatedAt(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should create FoodNutrientEntity with full constructor")
    void shouldCreateFoodNutrientEntityWithFullConstructor() {
        // Given
        Long id = 1L;
        Double value = 10.5;
        String source = "CIQUAL";
        Double confidence = 0.95;
        LocalDateTime createdAt = LocalDateTime.now();

        // When
        FoodNutrientEntity entity = new FoodNutrientEntity(id, food, nutrient, value, source, confidence, createdAt);

        // Then
        assertThat(entity.getId()).isEqualTo(id);
        assertThat(entity.getFood()).isEqualTo(food);
        assertThat(entity.getNutrient()).isEqualTo(nutrient);
        assertThat(entity.getValue()).isEqualTo(value);
        assertThat(entity.getSource()).isEqualTo(source);
        assertThat(entity.getConfidence()).isEqualTo(confidence);
        assertThat(entity.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    @DisplayName("Should create FoodNutrientEntity with default constructor and setters")
    void shouldCreateFoodNutrientEntityWithDefaultConstructorAndSetters() {
        // Given
        FoodNutrientEntity entity = new FoodNutrientEntity();
        Long id = 1L;
        Double value = 15.0;
        String source = "USDA";
        Double confidence = 0.98;
        LocalDateTime createdAt = LocalDateTime.now();

        // When
        entity.setId(id);
        entity.setFood(food);
        entity.setNutrient(nutrient);
        entity.setValue(value);
        entity.setSource(source);
        entity.setConfidence(confidence);
        entity.setCreatedAt(createdAt);

        // Then
        assertThat(entity.getId()).isEqualTo(id);
        assertThat(entity.getFood()).isEqualTo(food);
        assertThat(entity.getNutrient()).isEqualTo(nutrient);
        assertThat(entity.getValue()).isEqualTo(value);
        assertThat(entity.getSource()).isEqualTo(source);
        assertThat(entity.getConfidence()).isEqualTo(confidence);
        assertThat(entity.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    @DisplayName("Should auto-set createdAt and confidence on @PrePersist")
    void shouldAutoSetCreatedAtAndConfidenceOnPrePersist() {
        // Given
        FoodNutrientEntity entity = new FoodNutrientEntity();
        entity.setFood(food);
        entity.setNutrient(nutrient);
        entity.setValue(10.5);
        entity.setSource("CIQUAL");

        // When
        entity.onCreate(); // Simulate @PrePersist callback

        // Then
        assertThat(entity.getCreatedAt()).isNotNull();
        assertThat(entity.getCreatedAt()).isBeforeOrEqualTo(LocalDateTime.now());
        assertThat(entity.getConfidence()).isEqualTo(1.0); // Default confidence
    }

    @Test
    @DisplayName("Should not override createdAt if already set on @PrePersist")
    void shouldNotOverrideCreatedAtIfAlreadySetOnPrePersist() {
        // Given
        LocalDateTime existingCreatedAt = LocalDateTime.now().minusDays(1);
        FoodNutrientEntity entity = new FoodNutrientEntity();
        entity.setFood(food);
        entity.setNutrient(nutrient);
        entity.setValue(10.5);
        entity.setSource("CIQUAL");
        entity.setCreatedAt(existingCreatedAt);

        // When
        entity.onCreate(); // Simulate @PrePersist callback

        // Then
        assertThat(entity.getCreatedAt()).isEqualTo(existingCreatedAt);
    }

    @Test
    @DisplayName("Should not override confidence if already set on @PrePersist")
    void shouldNotOverrideConfidenceIfAlreadySetOnPrePersist() {
        // Given
        Double existingConfidence = 0.85;
        FoodNutrientEntity entity = new FoodNutrientEntity();
        entity.setFood(food);
        entity.setNutrient(nutrient);
        entity.setValue(10.5);
        entity.setSource("CIQUAL");
        entity.setConfidence(existingConfidence);

        // When
        entity.onCreate(); // Simulate @PrePersist callback

        // Then
        assertThat(entity.getConfidence()).isEqualTo(existingConfidence);
    }

    @Test
    @DisplayName("Should implement equals based on ID")
    void shouldImplementEqualsBasedOnId() {
        // Given
        FoodNutrientEntity entity1 = new FoodNutrientEntity(1L, food, nutrient, 10.5, "CIQUAL", 1.0, LocalDateTime.now());
        FoodNutrientEntity entity2 = new FoodNutrientEntity(1L, food, nutrient, 20.0, "USDA", 0.9, LocalDateTime.now());
        FoodNutrientEntity entity3 = new FoodNutrientEntity(2L, food, nutrient, 10.5, "CIQUAL", 1.0, LocalDateTime.now());

        // When & Then
        assertThat(entity1).isEqualTo(entity2); // Same ID
        assertThat(entity1).isNotEqualTo(entity3); // Different ID
    }

    @Test
    @DisplayName("Should implement hashCode based on ID")
    void shouldImplementHashCodeBasedOnId() {
        // Given
        FoodNutrientEntity entity1 = new FoodNutrientEntity(1L, food, nutrient, 10.5, "CIQUAL", 1.0, LocalDateTime.now());
        FoodNutrientEntity entity2 = new FoodNutrientEntity(1L, food, nutrient, 20.0, "USDA", 0.9, LocalDateTime.now());

        // When & Then
        assertThat(entity1.hashCode()).isEqualTo(entity2.hashCode());
    }

    @Test
    @DisplayName("Should implement toString with nutrient name")
    void shouldImplementToStringWithNutrientName() {
        // Given
        FoodNutrientEntity entity = new FoodNutrientEntity(1L, food, nutrient, 10.5, "CIQUAL", 1.0, LocalDateTime.now());

        // When
        String toString = entity.toString();

        // Then
        assertThat(toString).contains("FoodNutrientEntity");
        assertThat(toString).contains("id=1");
        assertThat(toString).contains("nutrient=Protéines");
        assertThat(toString).contains("value=10.5");
        assertThat(toString).contains("source='CIQUAL'");
        assertThat(toString).contains("confidence=1.0");
    }

    @Test
    @DisplayName("Should handle toString with null nutrient")
    void shouldHandleToStringWithNullNutrient() {
        // Given
        FoodNutrientEntity entity = new FoodNutrientEntity(1L, food, null, 10.5, "CIQUAL", 1.0, LocalDateTime.now());

        // When
        String toString = entity.toString();

        // Then
        assertThat(toString).contains("FoodNutrientEntity");
        assertThat(toString).contains("nutrient=null");
    }

    @Test
    @DisplayName("Should handle equals with null and different class")
    void shouldHandleEqualsWithNullAndDifferentClass() {
        // Given
        FoodNutrientEntity entity = new FoodNutrientEntity(1L, food, nutrient, 10.5, "CIQUAL", 1.0, LocalDateTime.now());

        // When & Then
        assertThat(entity).isNotEqualTo(null);
        assertThat(entity).isNotEqualTo("Not a FoodNutrientEntity");
        assertThat(entity).isEqualTo(entity); // Same instance
    }

    @Test
    @DisplayName("Should allow null values for optional fields")
    void shouldAllowNullValuesForOptionalFields() {
        // Given & When
        FoodNutrientEntity entity = new FoodNutrientEntity(null, null, null, 10.5, "CIQUAL", null, null);

        // Then
        assertThat(entity.getId()).isNull();
        assertThat(entity.getFood()).isNull();
        assertThat(entity.getNutrient()).isNull();
        assertThat(entity.getConfidence()).isNull();
        assertThat(entity.getCreatedAt()).isNull();
    }
}
