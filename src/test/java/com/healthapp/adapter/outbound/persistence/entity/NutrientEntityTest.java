package com.healthapp.adapter.outbound.persistence.entity;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for NutrientEntity JPA entity.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 */
@DisplayName("NutrientEntity JPA Entity Tests")
class NutrientEntityTest {

    @Test
    @DisplayName("Should create NutrientEntity with full constructor")
    void shouldCreateNutrientEntityWithFullConstructor() {
        // Given
        Long id = 1L;
        String name = "Protéines";
        String unit = "g";
        String infoodsCode = "PROT";
        LocalDateTime createdAt = LocalDateTime.now();

        // When
        NutrientEntity entity = new NutrientEntity(id, name, unit, infoodsCode, createdAt);

        // Then
        assertThat(entity.getId()).isEqualTo(id);
        assertThat(entity.getName()).isEqualTo(name);
        assertThat(entity.getUnit()).isEqualTo(unit);
        assertThat(entity.getInfoodsCode()).isEqualTo(infoodsCode);
        assertThat(entity.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    @DisplayName("Should create NutrientEntity with default constructor and setters")
    void shouldCreateNutrientEntityWithDefaultConstructorAndSetters() {
        // Given
        NutrientEntity entity = new NutrientEntity();
        Long id = 1L;
        String name = "Vitamine C";
        String unit = "mg";
        String infoodsCode = "VITC";
        LocalDateTime createdAt = LocalDateTime.now();

        // When
        entity.setId(id);
        entity.setName(name);
        entity.setUnit(unit);
        entity.setInfoodsCode(infoodsCode);
        entity.setCreatedAt(createdAt);

        // Then
        assertThat(entity.getId()).isEqualTo(id);
        assertThat(entity.getName()).isEqualTo(name);
        assertThat(entity.getUnit()).isEqualTo(unit);
        assertThat(entity.getInfoodsCode()).isEqualTo(infoodsCode);
        assertThat(entity.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    @DisplayName("Should auto-set createdAt on @PrePersist")
    void shouldAutoSetCreatedAtOnPrePersist() {
        // Given
        NutrientEntity entity = new NutrientEntity();
        entity.setName("Calcium");
        entity.setUnit("mg");
        entity.setInfoodsCode("CA");

        // When
        entity.onCreate(); // Simulate @PrePersist callback

        // Then
        assertThat(entity.getCreatedAt()).isNotNull();
        assertThat(entity.getCreatedAt()).isBeforeOrEqualTo(LocalDateTime.now());
    }

    @Test
    @DisplayName("Should not override createdAt if already set on @PrePersist")
    void shouldNotOverrideCreatedAtIfAlreadySetOnPrePersist() {
        // Given
        LocalDateTime existingCreatedAt = LocalDateTime.now().minusDays(1);
        NutrientEntity entity = new NutrientEntity();
        entity.setName("Fer");
        entity.setUnit("mg");
        entity.setInfoodsCode("FE");
        entity.setCreatedAt(existingCreatedAt);

        // When
        entity.onCreate(); // Simulate @PrePersist callback

        // Then
        assertThat(entity.getCreatedAt()).isEqualTo(existingCreatedAt);
    }

    @Test
    @DisplayName("Should implement equals based on ID")
    void shouldImplementEqualsBasedOnId() {
        // Given
        NutrientEntity entity1 = new NutrientEntity(1L, "Protéines", "g", "PROT", LocalDateTime.now());
        NutrientEntity entity2 = new NutrientEntity(1L, "Different Name", "mg", "DIFF", LocalDateTime.now());
        NutrientEntity entity3 = new NutrientEntity(2L, "Protéines", "g", "PROT", LocalDateTime.now());

        // When & Then
        assertThat(entity1).isEqualTo(entity2); // Same ID
        assertThat(entity1).isNotEqualTo(entity3); // Different ID
    }

    @Test
    @DisplayName("Should implement hashCode based on ID")
    void shouldImplementHashCodeBasedOnId() {
        // Given
        NutrientEntity entity1 = new NutrientEntity(1L, "Protéines", "g", "PROT", LocalDateTime.now());
        NutrientEntity entity2 = new NutrientEntity(1L, "Different Name", "mg", "DIFF", LocalDateTime.now());

        // When & Then
        assertThat(entity1.hashCode()).isEqualTo(entity2.hashCode());
    }

    @Test
    @DisplayName("Should implement toString")
    void shouldImplementToString() {
        // Given
        NutrientEntity entity = new NutrientEntity(1L, "Protéines", "g", "PROT", LocalDateTime.now());

        // When
        String toString = entity.toString();

        // Then
        assertThat(toString).contains("NutrientEntity");
        assertThat(toString).contains("id=1");
        assertThat(toString).contains("name='Protéines'");
        assertThat(toString).contains("unit='g'");
        assertThat(toString).contains("infoodsCode='PROT'");
    }

    @Test
    @DisplayName("Should handle equals with null and different class")
    void shouldHandleEqualsWithNullAndDifferentClass() {
        // Given
        NutrientEntity entity = new NutrientEntity(1L, "Protéines", "g", "PROT", LocalDateTime.now());

        // When & Then
        assertThat(entity).isNotEqualTo(null);
        assertThat(entity).isNotEqualTo("Not a NutrientEntity");
        assertThat(entity).isEqualTo(entity); // Same instance
    }

    @Test
    @DisplayName("Should allow null values for optional fields")
    void shouldAllowNullValuesForOptionalFields() {
        // Given & When
        NutrientEntity entity = new NutrientEntity(null, "Test", "g", null, null);

        // Then
        assertThat(entity.getId()).isNull();
        assertThat(entity.getInfoodsCode()).isNull();
        assertThat(entity.getCreatedAt()).isNull();
    }
}
