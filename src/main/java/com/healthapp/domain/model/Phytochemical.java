package com.healthapp.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Pure domain entity for Phytochemical - NO framework dependencies
 * Represents a bioactive plant compound (e.g., Quercetin, Beta-carotene, Lycopene)
 * Story 1.4: USDA FoodData Central Source Adapter
 */
public class Phytochemical {

    private Long id;
    private String code;           // e.g., "QUER", "BCAR", "LYCO"
    private String name;           // e.g., "Quercetin", "Beta-carotene", "Lycopene"
    private String description;    // Additional information about the phytochemical
    private LocalDateTime createdAt;

    // Default constructor
    public Phytochemical() {
    }

    // Full constructor (with ID for mapping from persistence)
    public Phytochemical(Long id, String code, String name, String description, LocalDateTime createdAt) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
    }

    // Business constructor (without ID for new entities)
    public Phytochemical(String code, String name, String description) {
        this(null, code, name, description, null);
    }

    // Convenience constructor without description
    public Phytochemical(String code, String name) {
        this(null, code, name, null, null);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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
        Phytochemical that = (Phytochemical) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Phytochemical{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
