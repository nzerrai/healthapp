package com.healthapp.adapter.outbound.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * JPA Entity for FoodPhytochemical persistence.
 * This is an ADAPTER layer entity - uses JPA annotations.
 * Maps to table: food_phytochemicals
 * Story 1.4: USDA FoodData Central Source Adapter
 */
@Entity
@Table(name = "food_phytochemicals",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_food_phytochemical_source",
                          columnNames = {"food_id", "phytochemical_id", "source"})
    },
    indexes = {
        @Index(name = "idx_food_phytochemicals_food", columnList = "food_id"),
        @Index(name = "idx_food_phytochemicals_phyto", columnList = "phytochemical_id"),
        @Index(name = "idx_food_phytochemicals_composite", columnList = "food_id, phytochemical_id, source")
    }
)
public class FoodPhytochemicalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "food_id", nullable = false)
    private FoodEntity food;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "phytochemical_id", nullable = false)
    private PhytochemicalEntity phytochemical;

    @Column(name = "amount")
    private Double amount;

    @Column(name = "unit", length = 20)
    private String unit;

    @Column(name = "source", nullable = false, length = 50)
    private String source;

    @Column(name = "extraction_date")
    private LocalDate extractionDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    // Constructors
    public FoodPhytochemicalEntity() {
    }

    public FoodPhytochemicalEntity(Long id, FoodEntity food, PhytochemicalEntity phytochemical,
                                    Double amount, String unit, String source,
                                    LocalDate extractionDate, LocalDateTime createdAt) {
        this.id = id;
        this.food = food;
        this.phytochemical = phytochemical;
        this.amount = amount;
        this.unit = unit;
        this.source = source;
        this.extractionDate = extractionDate;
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

    public PhytochemicalEntity getPhytochemical() {
        return phytochemical;
    }

    public void setPhytochemical(PhytochemicalEntity phytochemical) {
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

    public LocalDate getExtractionDate() {
        return extractionDate;
    }

    public void setExtractionDate(LocalDate extractionDate) {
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
        FoodPhytochemicalEntity that = (FoodPhytochemicalEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "FoodPhytochemicalEntity{" +
                "id=" + id +
                ", phytochemical=" + (phytochemical != null ? phytochemical.getName() : "null") +
                ", amount=" + amount +
                ", unit='" + unit + '\'' +
                ", source='" + source + '\'' +
                ", extractionDate=" + extractionDate +
                '}';
    }
}
