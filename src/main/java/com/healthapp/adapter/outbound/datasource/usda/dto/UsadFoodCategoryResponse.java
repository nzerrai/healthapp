package com.healthapp.adapter.outbound.datasource.usda.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for USDA FoodData Central API food category response.
 * Story 1.4: USDA FoodData Central Source Adapter
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsadFoodCategoryResponse {

    @JsonProperty("id")
    private Long id;                    // Category ID

    @JsonProperty("code")
    private String code;                // Category code

    @JsonProperty("description")
    private String description;         // Category description

    // Default constructor
    public UsadFoodCategoryResponse() {
    }

    // Full constructor
    public UsadFoodCategoryResponse(Long id, String code, String description) {
        this.id = id;
        this.code = code;
        this.description = description;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "UsadFoodCategoryResponse{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
