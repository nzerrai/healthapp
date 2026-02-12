package com.healthapp.adapter.outbound.datasource.usda.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for USDA FoodData Central API food nutrient response.
 * Represents a nutrient value for a specific food.
 * Story 1.4: USDA FoodData Central Source Adapter
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsadFoodNutrientResponse {

    @JsonProperty("type")
    private String type;                            // Nutrient type (e.g., "FoodNutrient")

    @JsonProperty("id")
    private Long id;                                // Food nutrient ID

    @JsonProperty("nutrient")
    private UsadNutrientResponse nutrient;          // Nested nutrient object

    @JsonProperty("amount")
    private Double amount;                          // Nutrient amount (numeric value)

    @JsonProperty("dataPoints")
    private Integer dataPoints;                     // Number of data points used

    @JsonProperty("min")
    private Double min;                             // Minimum value

    @JsonProperty("max")
    private Double max;                             // Maximum value

    @JsonProperty("median")
    private Double median;                          // Median value

    // Default constructor
    public UsadFoodNutrientResponse() {
    }

    // Getters and Setters
    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UsadNutrientResponse getNutrient() {
        return nutrient;
    }

    public void setNutrient(UsadNutrientResponse nutrient) {
        this.nutrient = nutrient;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Integer getDataPoints() {
        return dataPoints;
    }

    public void setDataPoints(Integer dataPoints) {
        this.dataPoints = dataPoints;
    }

    public Double getMin() {
        return min;
    }

    public void setMin(Double min) {
        this.min = min;
    }

    public Double getMax() {
        return max;
    }

    public void setMax(Double max) {
        this.max = max;
    }

    public Double getMedian() {
        return median;
    }

    public void setMedian(Double median) {
        this.median = median;
    }

    @Override
    public String toString() {
        return "UsadFoodNutrientResponse{" +
                "nutrient=" + (nutrient != null ? nutrient.getName() : "null") +
                ", amount=" + amount +
                '}';
    }
}
