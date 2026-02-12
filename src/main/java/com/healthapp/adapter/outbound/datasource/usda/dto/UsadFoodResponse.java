package com.healthapp.adapter.outbound.datasource.usda.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO for USDA FoodData Central API food response.
 * Maps JSON structure from FDC API v1 /food/{fdcId} and /foods/search endpoints.
 * Story 1.4: USDA FoodData Central Source Adapter
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsadFoodResponse {

    @JsonProperty("fdcId")
    private Long fdcId;                                     // FDC unique food identifier

    @JsonProperty("description")
    private String description;                             // Food name/description

    @JsonProperty("dataType")
    private String dataType;                                // "Foundation", "SR Legacy", "Branded", "Survey (FNDDS)"

    @JsonProperty("publicationDate")
    private String publicationDate;                         // Publication date (ISO format)

    @JsonProperty("foodNutrients")
    private List<UsadFoodNutrientResponse> foodNutrients;   // List of nutrients with values

    @JsonProperty("foodComponents")
    private List<UsadFoodComponentResponse> foodComponents; // List of food components (phytochemicals)

    @JsonProperty("foodCategory")
    private String foodCategory;          // Food category (optional) - USDA API returns as string

    @JsonProperty("foodCode")
    private String foodCode;                                // Food code (optional)

    @JsonProperty("scientificName")
    private String scientificName;                          // Scientific name (optional)

    // Default constructor
    public UsadFoodResponse() {
        this.foodNutrients = new ArrayList<>();
        this.foodComponents = new ArrayList<>();
    }

    // Getters and Setters
    public Long getFdcId() {
        return fdcId;
    }

    public void setFdcId(Long fdcId) {
        this.fdcId = fdcId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    public String getPublicationDate() {
        return publicationDate;
    }

    public void setPublicationDate(String publicationDate) {
        this.publicationDate = publicationDate;
    }

    public List<UsadFoodNutrientResponse> getFoodNutrients() {
        return foodNutrients;
    }

    public void setFoodNutrients(List<UsadFoodNutrientResponse> foodNutrients) {
        this.foodNutrients = foodNutrients != null ? foodNutrients : new ArrayList<>();
    }

    public List<UsadFoodComponentResponse> getFoodComponents() {
        return foodComponents;
    }

    public void setFoodComponents(List<UsadFoodComponentResponse> foodComponents) {
        this.foodComponents = foodComponents != null ? foodComponents : new ArrayList<>();
    }

    public String getFoodCategory() {
        return foodCategory;
    }

    public void setFoodCategory(String foodCategory) {
        this.foodCategory = foodCategory;
    }

    public String getFoodCode() {
        return foodCode;
    }

    public void setFoodCode(String foodCode) {
        this.foodCode = foodCode;
    }

    public String getScientificName() {
        return scientificName;
    }

    public void setScientificName(String scientificName) {
        this.scientificName = scientificName;
    }

    @Override
    public String toString() {
        return "UsadFoodResponse{" +
                "fdcId=" + fdcId +
                ", description='" + description + '\'' +
                ", dataType='" + dataType + '\'' +
                ", nutrientsCount=" + (foodNutrients != null ? foodNutrients.size() : 0) +
                ", componentsCount=" + (foodComponents != null ? foodComponents.size() : 0) +
                '}';
    }
}
