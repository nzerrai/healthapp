package com.healthapp.adapter.outbound.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * JPA Entity for Nutrient persistence.
 * This is an ADAPTER layer entity - uses JPA annotations.
 * Maps to table: nutrients
 * Story 1.3: CIQUAL-ANSES Source Adapter
 */
@Entity
@Table(name = "nutrients", indexes = {
    @Index(name = "idx_nutrients_name", columnList = "name"),
    @Index(name = "idx_nutrients_infoods", columnList = "infoods_code")
})
public class NutrientEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "unit", nullable = false, length = 20)
    private String unit;

    @Column(name = "infoods_code", unique = true, length = 20)
    private String infoodsCode;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    // Constructors
    public NutrientEntity() {
    }

    public NutrientEntity(Long id, String name, String unit, String infoodsCode, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.unit = unit;
        this.infoodsCode = infoodsCode;
        this.createdAt = createdAt;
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
        NutrientEntity that = (NutrientEntity) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "NutrientEntity{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", unit='" + unit + '\'' +
                ", infoodsCode='" + infoodsCode + '\'' +
                '}';
    }
}
