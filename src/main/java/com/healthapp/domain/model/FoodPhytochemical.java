package com.healthapp.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Value Object representing a phytochemical value for a specific food.
 * This is a pure domain model - NO framework dependencies
 * Story 1.4: USDA FoodData Central Source Adapter
 */
public class FoodPhytochemical {

    private Long id;
    private Phytochemical phytochemical;  // Reference to the phytochemical
    private Double amount;                // Amount (e.g., 5.2 for 5.2mg per 100g)
    private String unit;                  // Unit (e.g., "mg", "µg", "g")
    private String source;                // Data source (e.g., "USDA", "PFAF")
    private LocalDateTime extractionDate; // When this data was extracted
    private LocalDateTime createdAt;

    // Default constructor
    public FoodPhytochemical() {
    }

    // Full constructor (with ID for mapping from persistence)
    public FoodPhytochemical(Long id, Phytochemical phytochemical, Double amount, String unit,
                             String source, LocalDateTime extractionDate, LocalDateTime createdAt) {
        this.id = id;
        this.phytochemical = phytochemical;
        this.amount = amount;
        this.unit = unit;
        this.source = source;
        this.extractionDate = extractionDate;
        this.createdAt = createdAt;
    }

    // Business constructor (without ID for new entities)
    public FoodPhytochemical(Phytochemical phytochemical, Double amount, String unit, String source, LocalDateTime extractionDate) {
        this(null, phytochemical, amount, unit, source, extractionDate, null);
    }

    // Convenience constructor without extraction date
    public FoodPhytochemical(Phytochemical phytochemical, Double amount, String unit, String source) {
        this(null, phytochemical, amount, unit, source, null, null);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Phytochemical getPhytochemical() {
        return phytochemical;
    }

    public void setPhytochemical(Phytochemical phytochemical) {
        this.phytochemical = phytochemical;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public LocalDateTime getExtractionDate() {
        return extractionDate;
    }

    public void setExtractionDate(LocalDateTime extractionDate) {
        this.extractionDate = extractionDate;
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
        FoodPhytochemical that = (FoodPhytochemical) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "FoodPhytochemical{" +
                "id=" + id +
                ", phytochemical=" + (phytochemical != null ? phytochemical.getName() : "null") +
                ", amount=" + amount +
                ", unit='" + unit + '\'' +
                ", source='" + source + '\'' +
                ", extractionDate=" + extractionDate +
                '}';
    }
}
