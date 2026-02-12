package com.healthapp.adapter.outbound.datasource.usda.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for USDA FoodData Central API food component response.
 * Represents food components including phytochemicals.
 * Story 1.4: USDA FoodData Central Source Adapter - Phytochemical extraction
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsadFoodComponentResponse {

    @JsonProperty("id")
    private Long id;                        // Component ID

    @JsonProperty("name")
    private String name;                    // Component name (e.g., "Beta-carotene", "Quercetin")

    @JsonProperty("pctWeight")
    private Double pctWeight;               // Percentage by weight

    @JsonProperty("isRefuse")
    private Boolean isRefuse;               // Whether this is refuse/waste

    @JsonProperty("gramWeight")
    private Double gramWeight;              // Weight in grams

    @JsonProperty("dataPoints")
    private Integer dataPoints;             // Number of data points

    @JsonProperty("minYearAcquired")
    private Integer minYearAcquired;        // Earliest acquisition year

    // Default constructor
    public UsadFoodComponentResponse() {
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

    public Double getPctWeight() {
        return pctWeight;
    }

    public void setPctWeight(Double pctWeight) {
        this.pctWeight = pctWeight;
    }

    public Boolean getIsRefuse() {
        return isRefuse;
    }

    public void setIsRefuse(Boolean isRefuse) {
        this.isRefuse = isRefuse;
    }

    public Double getGramWeight() {
        return gramWeight;
    }

    public void setGramWeight(Double gramWeight) {
        this.gramWeight = gramWeight;
    }

    public Integer getDataPoints() {
        return dataPoints;
    }

    public void setDataPoints(Integer dataPoints) {
        this.dataPoints = dataPoints;
    }

    public Integer getMinYearAcquired() {
        return minYearAcquired;
    }

    public void setMinYearAcquired(Integer minYearAcquired) {
        this.minYearAcquired = minYearAcquired;
    }

    @Override
    public String toString() {
        return "UsadFoodComponentResponse{" +
                "name='" + name + '\'' +
                ", pctWeight=" + pctWeight +
                ", gramWeight=" + gramWeight +
                '}';
    }
}
