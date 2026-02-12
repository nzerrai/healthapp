package com.healthapp.adapter.outbound.datasource.canadian.dto;

/**
 * DTO for CNF (Canadian Nutrient File) CSV row mapping.
 * Story 1.5: CNF & CoFID Adapters - AC#1
 */
public class CnfFoodResponse {

    private String foodCode;          // CNF unique identifier
    private String foodName;          // Food description
    private Double energyKcal;        // Energy in kcal per 100g
    private Double energyKj;          // Energy in kJ per 100g
    private Double protein;           // Protein in grams
    private Double fat;               // Total fat in grams
    private Double carbohydrate;      // Total carbohydrate in grams
    private Double fiber;             // Dietary fiber in grams
    private Double vitaminA;          // Vitamin A in µg
    private Double vitaminC;          // Vitamin C in mg
    private Double vitaminD;          // Vitamin D in µg
    private Double iron;              // Iron in mg
    private Double calcium;           // Calcium in mg
    private String source;            // Data source (always "CNF")

    public CnfFoodResponse() {
        this.source = "CNF";
    }

    public CnfFoodResponse(String foodCode, String foodName) {
        this.foodCode = foodCode;
        this.foodName = foodName;
        this.source = "CNF";
    }

    // Getters & Setters
    public String getFoodCode() {
        return foodCode;
    }

    public void setFoodCode(String foodCode) {
        this.foodCode = foodCode;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public Double getEnergyKcal() {
        return energyKcal;
    }

    public void setEnergyKcal(Double energyKcal) {
        this.energyKcal = energyKcal;
    }

    public Double getEnergyKj() {
        return energyKj;
    }

    public void setEnergyKj(Double energyKj) {
        this.energyKj = energyKj;
    }

    public Double getProtein() {
        return protein;
    }

    public void setProtein(Double protein) {
        this.protein = protein;
    }

    public Double getFat() {
        return fat;
    }

    public void setFat(Double fat) {
        this.fat = fat;
    }

    public Double getCarbohydrate() {
        return carbohydrate;
    }

    public void setCarbohydrate(Double carbohydrate) {
        this.carbohydrate = carbohydrate;
    }

    public Double getFiber() {
        return fiber;
    }

    public void setFiber(Double fiber) {
        this.fiber = fiber;
    }

    public Double getVitaminA() {
        return vitaminA;
    }

    public void setVitaminA(Double vitaminA) {
        this.vitaminA = vitaminA;
    }

    public Double getVitaminC() {
        return vitaminC;
    }

    public void setVitaminC(Double vitaminC) {
        this.vitaminC = vitaminC;
    }

    public Double getVitaminD() {
        return vitaminD;
    }

    public void setVitaminD(Double vitaminD) {
        this.vitaminD = vitaminD;
    }

    public Double getIron() {
        return iron;
    }

    public void setIron(Double iron) {
        this.iron = iron;
    }

    public Double getCalcium() {
        return calcium;
    }

    public void setCalcium(Double calcium) {
        this.calcium = calcium;
    }

    public String getSource() {
        return source;
    }
}
