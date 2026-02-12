package com.healthapp.adapter.outbound.datasource.usda.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for USDA FoodData Central API nutrient response.
 * Maps JSON structure from FDC API v1.
 * Story 1.4: USDA FoodData Central Source Adapter
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsadNutrientResponse {

    @JsonProperty("id")
    private Integer id;              // USDA nutrient ID (e.g., 203 = Protein)

    @JsonProperty("number")
    private String number;           // Nutrient number (alternative ID)

    @JsonProperty("name")
    private String name;             // Nutrient name (e.g., "Protein")

    @JsonProperty("rank")
    private Integer rank;            // Display order rank

    @JsonProperty("unitName")
    private String unitName;         // Unit (e.g., "g", "mg", "µg", "kcal")

    // Default constructor
    public UsadNutrientResponse() {
    }

    // Full constructor
    public UsadNutrientResponse(Integer id, String number, String name, Integer rank, String unitName) {
        this.id = id;
        this.number = number;
        this.name = name;
        this.rank = rank;
        this.unitName = unitName;
    }

    // Getters and Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getRank() {
        return rank;
    }

    public void setRank(Integer rank) {
        this.rank = rank;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    @Override
    public String toString() {
        return "UsadNutrientResponse{" +
                "id=" + id +
                ", number='" + number + '\'' +
                ", name='" + name + '\'' +
                ", unitName='" + unitName + '\'' +
                '}';
    }
}
