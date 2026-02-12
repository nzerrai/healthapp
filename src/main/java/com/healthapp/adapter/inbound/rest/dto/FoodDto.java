package com.healthapp.adapter.inbound.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

/**
 * DTO for serializing Food objects to JSON
 * Story 2.4: Extraction Data API
 */
public class FoodDto {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("source")
    private String source;

    @JsonProperty("energyKcal")
    private Double energyKcal;

    @JsonProperty("extractionDate")
    private LocalDateTime extractionDate;

    // Default constructor
    public FoodDto() {
    }

    // Full constructor
    public FoodDto(Long id, String name, String source, Double energyKcal, LocalDateTime extractionDate) {
        this.id = id;
        this.name = name;
        this.source = source;
        this.energyKcal = energyKcal;
        this.extractionDate = extractionDate;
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

    public Double getEnergyKcal() {
        return energyKcal;
    }

    public void setEnergyKcal(Double energyKcal) {
        this.energyKcal = energyKcal;
    }

    public LocalDateTime getExtractionDate() {
        return extractionDate;
    }

    public void setExtractionDate(LocalDateTime extractionDate) {
        this.extractionDate = extractionDate;
    }
}
