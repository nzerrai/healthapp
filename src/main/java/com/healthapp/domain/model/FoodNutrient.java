package com.healthapp.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Value Object representing a nutrient value for a specific food.
 * This is a pure domain model - NO framework dependencies
 * Story 1.3: CIQUAL-ANSES Source Adapter
 */
public class FoodNutrient {

    private Long id;
    private Nutrient nutrient;     // Reference to the nutrient
    private Double value;          // Nutritional value (e.g., 3.5 for 3.5g of protein per 100g)
    private String source;         // Data source (e.g., "CIQUAL", "USDA")
    private Double confidence;     // Confidence level 0.0-1.0 (1.0 = official data)
    private LocalDateTime createdAt;

    // Default constructor
    public FoodNutrient() {
    }

    // Full constructor (with ID for mapping from persistence)
    public FoodNutrient(Long id, Nutrient nutrient, Double value, String source, Double confidence, LocalDateTime createdAt) {
        this.id = id;
        this.nutrient = nutrient;
        this.value = value;
        this.source = source;
        this.confidence = confidence;
        this.createdAt = createdAt;
    }

    // Business constructor (without ID for new entities)
    public FoodNutrient(Nutrient nutrient, Double value, String source, Double confidence) {
        this(null, nutrient, value, source, confidence, null);
    }

    // Convenience constructor with default confidence 1.0
    public FoodNutrient(Nutrient nutrient, Double value, String source) {
        this(null, nutrient, value, source, 1.0, null);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Nutrient getNutrient() {
        return nutrient;
    }

    public void setNutrient(Nutrient nutrient) {
        this.nutrient = nutrient;
    }

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Double getConfidence() {
        return confidence;
    }

    public void setConfidence(Double confidence) {
        this.confidence = confidence;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FoodNutrient that = (FoodNutrient) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "FoodNutrient{" +
                "id=" + id +
                ", nutrient=" + (nutrient != null ? nutrient.getName() : "null") +
                ", value=" + value +
                ", source='" + source + '\'' +
                ", confidence=" + confidence +
                '}';
    }
}
