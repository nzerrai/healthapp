package com.healthapp.domain.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for FoodNutrient value object.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 */
@DisplayName("FoodNutrient Domain Model Tests")
class FoodNutrientTest {

    private Nutrient proteinNutrient;

    @BeforeEach
    void setUp() {
        proteinNutrient = new Nutrient(1L, "Protéines", "g", "PROT", LocalDateTime.now());
    }

    @Test
    @DisplayName("Should create FoodNutrient with convenience constructor (default confidence)")
    void shouldCreateFoodNutrientWithConvenienceConstructor() {
        // Given
        Double value = 3.5;
        String source = "CIQUAL";

        // When
        FoodNutrient foodNutrient = new FoodNutrient(proteinNutrient, value, source);

        // Then
        assertThat(foodNutrient.getNutrient()).isEqualTo(proteinNutrient);
        assertThat(foodNutrient.getValue()).isEqualTo(value);
        assertThat(foodNutrient.getSource()).isEqualTo(source);
        assertThat(foodNutrient.getConfidence()).isEqualTo(1.0); // Default confidence
        assertThat(foodNutrient.getId()).isNull();
        assertThat(foodNutrient.getCreatedAt()).isNull();
    }

    @Test
    @DisplayName("Should create FoodNutrient with business constructor")
    void shouldCreateFoodNutrientWithBusinessConstructor() {
        // Given
        Double value = 10.5;
        String source = "USDA";
        Double confidence = 0.95;

        // When
        FoodNutrient foodNutrient = new FoodNutrient(proteinNutrient, value, source, confidence);

        // Then
        assertThat(foodNutrient.getNutrient()).isEqualTo(proteinNutrient);
        assertThat(foodNutrient.getValue()).isEqualTo(value);
        assertThat(foodNutrient.getSource()).isEqualTo(source);
        assertThat(foodNutrient.getConfidence()).isEqualTo(confidence);
        assertThat(foodNutrient.getId()).isNull();
        assertThat(foodNutrient.getCreatedAt()).isNull();
    }

    @Test
    @DisplayName("Should create FoodNutrient with full constructor")
    void shouldCreateFoodNutrientWithFullConstructor() {
        // Given
        Long id = 1L;
        Double value = 25.0;
        String source = "CIQUAL";
        Double confidence = 1.0;
        LocalDateTime createdAt = LocalDateTime.now();

        // When
        FoodNutrient foodNutrient = new FoodNutrient(id, proteinNutrient, value, source, confidence, createdAt);

        // Then
        assertThat(foodNutrient.getId()).isEqualTo(id);
        assertThat(foodNutrient.getNutrient()).isEqualTo(proteinNutrient);
        assertThat(foodNutrient.getValue()).isEqualTo(value);
        assertThat(foodNutrient.getSource()).isEqualTo(source);
        assertThat(foodNutrient.getConfidence()).isEqualTo(confidence);
        assertThat(foodNutrient.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    @DisplayName("Should create FoodNutrient with default constructor and setters")
    void shouldCreateFoodNutrientWithDefaultConstructorAndSetters() {
        // Given
        FoodNutrient foodNutrient = new FoodNutrient();
        Long id = 1L;
        Double value = 15.0;
        String source = "ANSES";
        Double confidence = 0.98;
        LocalDateTime createdAt = LocalDateTime.now();

        // When
        foodNutrient.setId(id);
        foodNutrient.setNutrient(proteinNutrient);
        foodNutrient.setValue(value);
        foodNutrient.setSource(source);
        foodNutrient.setConfidence(confidence);
        foodNutrient.setCreatedAt(createdAt);

        // Then
        assertThat(foodNutrient.getId()).isEqualTo(id);
        assertThat(foodNutrient.getNutrient()).isEqualTo(proteinNutrient);
        assertThat(foodNutrient.getValue()).isEqualTo(value);
        assertThat(foodNutrient.getSource()).isEqualTo(source);
        assertThat(foodNutrient.getConfidence()).isEqualTo(confidence);
        assertThat(foodNutrient.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    @DisplayName("Should implement equals based on ID")
    void shouldImplementEqualsBasedOnId() {
        // Given
        FoodNutrient foodNutrient1 = new FoodNutrient(1L, proteinNutrient, 10.5, "CIQUAL", 1.0, LocalDateTime.now());
        FoodNutrient foodNutrient2 = new FoodNutrient(1L, proteinNutrient, 20.0, "USDA", 0.9, LocalDateTime.now());
        FoodNutrient foodNutrient3 = new FoodNutrient(2L, proteinNutrient, 10.5, "CIQUAL", 1.0, LocalDateTime.now());

        // When & Then
        assertThat(foodNutrient1).isEqualTo(foodNutrient2); // Same ID
        assertThat(foodNutrient1).isNotEqualTo(foodNutrient3); // Different ID
    }

    @Test
    @DisplayName("Should implement hashCode based on ID")
    void shouldImplementHashCodeBasedOnId() {
        // Given
        FoodNutrient foodNutrient1 = new FoodNutrient(1L, proteinNutrient, 10.5, "CIQUAL", 1.0, LocalDateTime.now());
        FoodNutrient foodNutrient2 = new FoodNutrient(1L, proteinNutrient, 20.0, "USDA", 0.9, LocalDateTime.now());

        // When & Then
        assertThat(foodNutrient1.hashCode()).isEqualTo(foodNutrient2.hashCode());
    }

    @Test
    @DisplayName("Should implement toString with nutrient name")
    void shouldImplementToStringWithNutrientName() {
        // Given
        FoodNutrient foodNutrient = new FoodNutrient(1L, proteinNutrient, 10.5, "CIQUAL", 1.0, LocalDateTime.now());

        // When
        String toString = foodNutrient.toString();

        // Then
        assertThat(toString).contains("FoodNutrient");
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
        FoodNutrient foodNutrient = new FoodNutrient(1L, null, 10.5, "CIQUAL", 1.0, LocalDateTime.now());

        // When
        String toString = foodNutrient.toString();

        // Then
        assertThat(toString).contains("FoodNutrient");
        assertThat(toString).contains("nutrient=null");
    }

    @Test
    @DisplayName("Should handle equals with null and different class")
    void shouldHandleEqualsWithNullAndDifferentClass() {
        // Given
        FoodNutrient foodNutrient = new FoodNutrient(1L, proteinNutrient, 10.5, "CIQUAL", 1.0, LocalDateTime.now());

        // When & Then
        assertThat(foodNutrient).isNotEqualTo(null);
        assertThat(foodNutrient).isNotEqualTo("Not a FoodNutrient");
        assertThat(foodNutrient).isEqualTo(foodNutrient); // Same instance
    }

    @Test
    @DisplayName("Should allow null values for optional fields")
    void shouldAllowNullValuesForOptionalFields() {
        // Given & When
        FoodNutrient foodNutrient = new FoodNutrient(null, null, 10.5, "CIQUAL", null, null);

        // Then
        assertThat(foodNutrient.getId()).isNull();
        assertThat(foodNutrient.getNutrient()).isNull();
        assertThat(foodNutrient.getConfidence()).isNull();
        assertThat(foodNutrient.getCreatedAt()).isNull();
    }
}
