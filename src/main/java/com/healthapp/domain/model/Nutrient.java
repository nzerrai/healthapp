package com.healthapp.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Pure domain entity for Nutrient - NO framework dependencies
 * Represents a single nutrient (e.g., Protein, Vitamin C, Calcium)
 * Story 1.3: CIQUAL-ANSES Source Adapter
 */
public class Nutrient {

    private Long id;
    private String name;           // e.g., "Protéines", "Vitamine C"
    private String unit;           // e.g., "g", "mg", "µg", "kcal"
    private String infoodsCode;    // INFOODS standard code (e.g., "PROT", "VITC", "CA")
    private LocalDateTime createdAt;

    // Default constructor
    public Nutrient() {
    }

    // Full constructor (with ID for mapping from persistence)
    public Nutrient(Long id, String name, String unit, String infoodsCode, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.unit = unit;
        this.infoodsCode = infoodsCode;
        this.createdAt = createdAt;
    }

    // Business constructor (without ID for new entities)
    public Nutrient(String name, String unit, String infoodsCode) {
        this(null, name, unit, infoodsCode, null);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getInfoodsCode() {
        return infoodsCode;
    }

    public void setInfoodsCode(String infoodsCode) {
        this.infoodsCode = infoodsCode;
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
        Nutrient nutrient = (Nutrient) o;
        return Objects.equals(id, nutrient.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Nutrient{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", unit='" + unit + '\'' +
                ", infoodsCode='" + infoodsCode + '\'' +
                '}';
    }
}
