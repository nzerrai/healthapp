package com.healthapp.adapter.outbound.datasource.ciqual.dto;

import java.util.HashMap;
import java.util.Map;

/**
 * DTO (Data Transfer Object) representing a row from Ciqual Excel file.
 * This is a temporary object used during parsing - NOT a domain model, NOT a JPA entity.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 * AC#1: Téléchargement et Parsing des Données Ciqual OpenData
 */
public class CiqualFoodRow {

    private String ciqualCode;      // e.g., "25005" for "Pomme crue"
    private String foodName;        // e.g., "Pomme, crue"
    private String foodGroup;       // e.g., "fruits, légumes, légumineuses et oléagineux"
    private Map<String, Double> nutrientValues; // e.g., {"Protéines (g)": 0.3, "Lipides (g)": 0.4}

    public CiqualFoodRow() {
        this.nutrientValues = new HashMap<>();
    }

    public CiqualFoodRow(String ciqualCode, String foodName, String foodGroup, Map<String, Double> nutrientValues) {
        this.ciqualCode = ciqualCode;
        this.foodName = foodName;
        this.foodGroup = foodGroup;
        this.nutrientValues = nutrientValues != null ? nutrientValues : new HashMap<>();
    }

    // Getters and Setters
    public String getCiqualCode() {
        return ciqualCode;
    }

    public void setCiqualCode(String ciqualCode) {
        this.ciqualCode = ciqualCode;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getFoodGroup() {
        return foodGroup;
    }

    public void setFoodGroup(String foodGroup) {
        this.foodGroup = foodGroup;
    }

    public Map<String, Double> getNutrientValues() {
        return nutrientValues;
    }

    public void setNutrientValues(Map<String, Double> nutrientValues) {
        this.nutrientValues = nutrientValues;
    }

    @Override
    public String toString() {
        return "CiqualFoodRow{" +
                "ciqualCode='" + ciqualCode + '\'' +
                ", foodName='" + foodName + '\'' +
                ", foodGroup='" + foodGroup + '\'' +
                ", nutrientCount=" + (nutrientValues != null ? nutrientValues.size() : 0) +
                '}';
    }
}
