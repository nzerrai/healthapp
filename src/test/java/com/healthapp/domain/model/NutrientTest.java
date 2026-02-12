package com.healthapp.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for Nutrient domain model.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 */
@DisplayName("Nutrient Domain Model Tests")
class NutrientTest {

    @Test
    @DisplayName("Should create nutrient with business constructor")
    void shouldCreateNutrientWithBusinessConstructor() {
        // Given
        String name = "Protéines";
        String unit = "g";
        String infoodsCode = "PROT";

        // When
        Nutrient nutrient = new Nutrient(name, unit, infoodsCode);

        // Then
        assertThat(nutrient.getName()).isEqualTo(name);
        assertThat(nutrient.getUnit()).isEqualTo(unit);
        assertThat(nutrient.getInfoodsCode()).isEqualTo(infoodsCode);
        assertThat(nutrient.getId()).isNull();
        assertThat(nutrient.getCreatedAt()).isNull();
    }

    @Test
    @DisplayName("Should create nutrient with full constructor")
    void shouldCreateNutrientWithFullConstructor() {
        // Given
        Long id = 1L;
        String name = "Vitamine C";
        String unit = "mg";
        String infoodsCode = "VITC";
        LocalDateTime createdAt = LocalDateTime.now();

        // When
        Nutrient nutrient = new Nutrient(id, name, unit, infoodsCode, createdAt);

        // Then
        assertThat(nutrient.getId()).isEqualTo(id);
        assertThat(nutrient.getName()).isEqualTo(name);
        assertThat(nutrient.getUnit()).isEqualTo(unit);
        assertThat(nutrient.getInfoodsCode()).isEqualTo(infoodsCode);
        assertThat(nutrient.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    @DisplayName("Should create nutrient with default constructor and setters")
    void shouldCreateNutrientWithDefaultConstructorAndSetters() {
        // Given
        Nutrient nutrient = new Nutrient();
        Long id = 1L;
        String name = "Calcium";
        String unit = "mg";
        String infoodsCode = "CA";
        LocalDateTime createdAt = LocalDateTime.now();

        // When
        nutrient.setId(id);
        nutrient.setName(name);
        nutrient.setUnit(unit);
        nutrient.setInfoodsCode(infoodsCode);
        nutrient.setCreatedAt(createdAt);

        // Then
        assertThat(nutrient.getId()).isEqualTo(id);
        assertThat(nutrient.getName()).isEqualTo(name);
        assertThat(nutrient.getUnit()).isEqualTo(unit);
        assertThat(nutrient.getInfoodsCode()).isEqualTo(infoodsCode);
        assertThat(nutrient.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    @DisplayName("Should implement equals based on ID")
    void shouldImplementEqualsBasedOnId() {
        // Given
        Nutrient nutrient1 = new Nutrient(1L, "Protéines", "g", "PROT", LocalDateTime.now());
        Nutrient nutrient2 = new Nutrient(1L, "Different Name", "mg", "DIFF", LocalDateTime.now());
        Nutrient nutrient3 = new Nutrient(2L, "Protéines", "g", "PROT", LocalDateTime.now());

        // When & Then
        assertThat(nutrient1).isEqualTo(nutrient2); // Same ID
        assertThat(nutrient1).isNotEqualTo(nutrient3); // Different ID
    }

    @Test
    @DisplayName("Should implement hashCode based on ID")
    void shouldImplementHashCodeBasedOnId() {
        // Given
        Nutrient nutrient1 = new Nutrient(1L, "Protéines", "g", "PROT", LocalDateTime.now());
        Nutrient nutrient2 = new Nutrient(1L, "Different Name", "mg", "DIFF", LocalDateTime.now());

        // When & Then
        assertThat(nutrient1.hashCode()).isEqualTo(nutrient2.hashCode());
    }

    @Test
    @DisplayName("Should implement toString")
    void shouldImplementToString() {
        // Given
        Nutrient nutrient = new Nutrient(1L, "Protéines", "g", "PROT", LocalDateTime.now());

        // When
        String toString = nutrient.toString();

        // Then
        assertThat(toString).contains("Nutrient");
        assertThat(toString).contains("id=1");
        assertThat(toString).contains("name='Protéines'");
        assertThat(toString).contains("unit='g'");
        assertThat(toString).contains("infoodsCode='PROT'");
    }

    @Test
    @DisplayName("Should allow null values for optional fields")
    void shouldAllowNullValuesForOptionalFields() {
        // Given & When
        Nutrient nutrient = new Nutrient(null, "Test", "g", null, null);

        // Then
        assertThat(nutrient.getId()).isNull();
        assertThat(nutrient.getInfoodsCode()).isNull();
        assertThat(nutrient.getCreatedAt()).isNull();
    }

    @Test
    @DisplayName("Should handle equals with null and different class")
    void shouldHandleEqualsWithNullAndDifferentClass() {
        // Given
        Nutrient nutrient = new Nutrient(1L, "Protéines", "g", "PROT", LocalDateTime.now());

        // When & Then
        assertThat(nutrient).isNotEqualTo(null);
        assertThat(nutrient).isNotEqualTo("Not a Nutrient");
        assertThat(nutrient).isEqualTo(nutrient); // Same instance
    }
}
