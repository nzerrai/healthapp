package com.healthapp.adapter.outbound.persistence.entity;

import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * JPA Entity for Food persistence - Infrastructure layer
 * This entity is mapped to the "foods" table in PostgreSQL
 */
@Entity
@Table(name = "foods")
public class FoodEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must not exceed 255 characters")
    @Column(nullable = false)
    private String name;

    @NotBlank(message = "Source is required")
    @Pattern(regexp = "^(USDA|CIQUAL|CNF|COFID|PFAF|DUKE)$",
             message = "Invalid source. Must be one of: USDA, CIQUAL, CNF, COFID, PFAF, DUKE")
    @Column(nullable = false, length = 50)
    private String source;

    @NotNull(message = "Extraction date is required")
    @Column(name = "extraction_date", nullable = false)
    private LocalDateTime extractionDate;

    @Type(JsonBinaryType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    // Story 1.3: OneToMany relationship with FoodNutrientEntity
    @OneToMany(mappedBy = "food", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<FoodNutrientEntity> nutrients = new ArrayList<>();

    // Story 1.6: OneToMany relationship with FoodPhytochemicalEntity
    @OneToMany(mappedBy = "food", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<FoodPhytochemicalEntity> phytochemicals = new ArrayList<>();

    // Constructors
    public FoodEntity() {
    }

    public FoodEntity(String name, String source, LocalDateTime extractionDate, Map<String, Object> metadata) {
        this.name = name;
        this.source = source;
        this.extractionDate = extractionDate;
        this.metadata = metadata;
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

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public void setMetadata(Map<String, Object> metadata) {
        this.metadata = metadata;
    }

    public List<FoodNutrientEntity> getNutrients() {
        return nutrients;
    }

    public void setNutrients(List<FoodNutrientEntity> nutrients) {
        this.nutrients = nutrients;
    }

    /**
     * Helper method to add a nutrient and maintain bidirectional relationship.
     * Story 1.3: Simplifies nutrient management.
     */
    public void addNutrient(FoodNutrientEntity nutrient) {
        nutrients.add(nutrient);
        nutrient.setFood(this);
    }

    public List<FoodPhytochemicalEntity> getPhytochemicals() {
        return phytochemicals;
    }

    public void setPhytochemicals(List<FoodPhytochemicalEntity> phytochemicals) {
        this.phytochemicals = phytochemicals;
    }

    /**
     * Helper method to add a phytochemical and maintain bidirectional relationship.
     * Story 1.6: Simplifies phytochemical management.
     */
    public void addPhytochemical(FoodPhytochemicalEntity phytochemical) {
        phytochemicals.add(phytochemical);
        phytochemical.setFood(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        FoodEntity foodEntity = (FoodEntity) o;
        return Objects.equals(id, foodEntity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "FoodEntity{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", source='" + source + '\'' +
                ", extractionDate=" + extractionDate +
                '}';
    }
}
