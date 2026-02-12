package com.healthapp.adapter.outbound.datasource.canadian.dto;

/**
 * Data Transfer Object for CoFID (Composition of Foods Integrated Dataset) foods.
 * Represents a single food record from UK Food Standards Authority CoFID CSV.
 *
 * Story 1.5: CNF & CoFID Adapters - AC#1
 *
 * CoFID specifics:
 * - Nutrient codes are UK-specific (different from USDA and CNF)
 * - Special values: "N" (not present), "*" (insufficient data), "N/A" (not analyzed)
 * - Energy provided in kcal and kJ
 */
public class CofidFoodResponse {

    private String foodCode;      // UK food code identifier
    private String foodName;      // Food description (often includes preparation method)
    private Double energyKcal;    // Energy in kilocalories
    private Double energyKj;      // Energy in kilojoules
    private Double protein;       // Total protein (g)
    private Double fat;           // Total fat (g)
    private Double carbohydrate;  // Total carbohydrate (g)
    private Double sugars;        // Total sugars (g)
    private Double fiber;         // Fiber (dietary fibre) (g)
    private Double vitaminA;      // Vitamin A (μg RAE)
    private Double vitaminC;      // Vitamin C (mg)
    private Double vitaminD;      // Vitamin D (μg)
    private Double iron;          // Iron (mg)
    private Double calcium;       // Calcium (mg)
    private Double sodium;        // Sodium (mg)
    private String dataQuality;   // Data quality indicator (e.g., "A", "B", "C")

    // Constructors
    public CofidFoodResponse() {
    }

    public CofidFoodResponse(String foodCode, String foodName) {
        this.foodCode = foodCode;
        this.foodName = foodName;
    }

    // Getters and Setters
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

    public Double getSugars() {
        return sugars;
    }

    public void setSugars(Double sugars) {
        this.sugars = sugars;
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

    public Double getSodium() {
        return sodium;
    }

    public void setSodium(Double sodium) {
        this.sodium = sodium;
    }

    public String getDataQuality() {
        return dataQuality;
    }

    public void setDataQuality(String dataQuality) {
        this.dataQuality = dataQuality;
    }

    @Override
    public String toString() {
        return "CofidFoodResponse{" +
                "foodCode='" + foodCode + '\'' +
                ", foodName='" + foodName + '\'' +
                ", energyKcal=" + energyKcal +
                ", dataQuality='" + dataQuality + '\'' +
                '}';
    }
}
