package com.healthapp.adapter.outbound.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * JPA Entity for FoodNutrient persistence.
 * This is an ADAPTER layer entity - uses JPA annotations.
 * Maps to table: food_nutrients
 * Story 1.3: CIQUAL-ANSES Source Adapter
 */
@Entity
@Table(name = "food_nutrients",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_food_nutrient_source",
                          columnNames = {"food_id", "nutrient_id", "source"})
    },
    indexes = {
        @Index(name = "idx_food_nutrients_food", columnList = "food_id"),
        @Index(name = "idx_food_nutrients_nutrient", columnList = "nutrient_id"),
        @Index(name = "idx_food_nutrients_composite", columnList = "food_id, nutrient_id, source")
    }
)
public class FoodNutrientEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "food_id", nullable = false)
    private FoodEntity food;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "nutrient_id", nullable = false)
    private NutrientEntity nutrient;

    @Column(name = "value", nullable = false)
    private Double value;

    @Column(name = "source", nullable = false, length = 50)
    private String source;

    @Column(name = "confidence")
    private Double confidence;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (confidence == null) {
            confidence = 1.0; // Default confidence for official data
        }
    }

    // Constructors
    public FoodNutrientEntity() {
    }

    public FoodNutrientEntity(Long id, FoodEntity food, NutrientEntity nutrient,
                              Double value, String source, Double confidence,
                              LocalDateTime createdAt) {
        this.id = id;
        this.food = food;
        this.nutrient = nutrient;
        this.value = value;
        this.source = source;
        this.confidence = confidence;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public FoodEntity getFood() {
        return food;
    }

    public void setFood(FoodEntity food) {
        this.food = food;
    }

    public NutrientEntity getNutrient() {
        return nutrient;
    }

    public void setNutrient(NutrientEntity nutrient) {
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
        FoodNutrientEntity that = (FoodNutrientEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "FoodNutrientEntity{" +
                "id=" + id +
                ", nutrient=" + (nutrient != null ? nutrient.getName() : "null") +
                ", value=" + value +
                ", source='" + source + '\'' +
                ", confidence=" + confidence +
                '}';
    }
}
