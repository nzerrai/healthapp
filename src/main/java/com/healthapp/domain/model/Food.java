package com.healthapp.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Pure domain entity for Food - NO framework dependencies
 * This is the core business model, free from JPA/Hibernate annotations
 */
public class Food {

    private Long id;
    private String name;
    private String source;
    private LocalDateTime extractionDate;
    private Map<String, Object> metadata;
    private List<FoodNutrient> nutrients; // Story 1.3: Nutrient composition
    private List<FoodPhytochemical> phytochemicals; // Story 1.4: Phytochemical composition

    // Default constructor
    public Food() {
        this.nutrients = new ArrayList<>();
        this.phytochemicals = new ArrayList<>();
    }

    // Full constructor (with ID for mapping from persistence)
    public Food(Long id, String name, String source, LocalDateTime extractionDate, Map<String, Object> metadata, List<FoodNutrient> nutrients, List<FoodPhytochemical> phytochemicals) {
        this.id = id;
        this.name = name;
        this.source = source;
        this.extractionDate = extractionDate;
        this.metadata = metadata;
        this.nutrients = nutrients != null ? nutrients : new ArrayList<>();
        this.phytochemicals = phytochemicals != null ? phytochemicals : new ArrayList<>();
    }

    // Overload for backward compatibility without phytochemicals
    public Food(Long id, String name, String source, LocalDateTime extractionDate, Map<String, Object> metadata, List<FoodNutrient> nutrients) {
        this(id, name, source, extractionDate, metadata, nutrients, new ArrayList<>());
    }

    // Business constructor (without ID for new entities)
    public Food(String name, String source, LocalDateTime extractionDate, Map<String, Object> metadata) {
        this(null, name, source, extractionDate, metadata, new ArrayList<>());
    }

    // Legacy constructor (for backward compatibility with existing code)
    public Food(Long id, String name, String source, LocalDateTime extractionDate, Map<String, Object> metadata) {
        this(id, name, source, extractionDate, metadata, new ArrayList<>());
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

    public List<FoodNutrient> getNutrients() {
        return nutrients;
    }

    public void setNutrients(List<FoodNutrient> nutrients) {
        this.nutrients = nutrients != null ? nutrients : new ArrayList<>();
    }

    public List<FoodPhytochemical> getPhytochemicals() {
        return phytochemicals;
    }

    public void setPhytochemicals(List<FoodPhytochemical> phytochemicals) {
        this.phytochemicals = phytochemicals != null ? phytochemicals : new ArrayList<>();
    }

    /**
     * Add a nutrient to this food.
     * Story 1.3: Domain method for building food composition.
     */
    public void addNutrient(FoodNutrient nutrient) {
        if (this.nutrients == null) {
            this.nutrients = new ArrayList<>();
        }
        this.nutrients.add(nutrient);
    }

    /**
     * Add a phytochemical to this food.
     * Story 1.4: Domain method for building phytochemical composition.
     */
    public void addPhytochemical(FoodPhytochemical phytochemical) {
        if (this.phytochemicals == null) {
            this.phytochemicals = new ArrayList<>();
        }
        this.phytochemicals.add(phytochemical);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Food food = (Food) o;
        return Objects.equals(id, food.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Food{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", source='" + source + '\'' +
                ", extractionDate=" + extractionDate +
                '}';
    }
}
