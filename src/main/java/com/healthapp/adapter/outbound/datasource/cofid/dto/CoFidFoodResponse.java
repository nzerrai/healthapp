package com.healthapp.adapter.outbound.datasource.cofid.dto;

/**
 * DTO for CoFID (Composition of Foods Integrated Dataset) food responses.
 * Maps CSV row to food data with energy and nutrients.
 * Story 1.5: CNF & CoFID Adapters - AC#1
 */
public class CoFidFoodResponse {

    private String foodCode;
    private String foodName;
    private Double energyKj;
    private Double energyKcal;
    private Double protein;
    private Double fat;
    private Double carbohydrate;
    private Double fiber;
    private Double sugar;
    private Double calcium;
    private Double iron;
    private Double magnesium;
    private Double phosphorus;
    private Double potassium;
    private Double sodium;
    private Double zinc;
    private Double vitaminA;
    private Double vitaminC;
    private Double vitaminD;
    private Double vitaminE;
    private Double vitaminK;
    private Double vitaminB12;
    private Double folate;
    private Double niacin;
    private Double riboflavin;
    private Double thiamine;
    private Double vitaminB6;
    private Double copper;
    private Double manganese;
    private Double selenium;
    private Double cholesterol;
    private Double saturatedFat;
    private Double monounsaturatedFat;
    private Double polyunsaturatedFat;
    private Double alcohol;

    // Constructors
    public CoFidFoodResponse() {
    }

    public CoFidFoodResponse(String foodCode, String foodName) {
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

    public Double getEnergyKj() {
        return energyKj;
    }

    public void setEnergyKj(Double energyKj) {
        this.energyKj = energyKj;
    }

    public Double getEnergyKcal() {
        return energyKcal;
    }

    public void setEnergyKcal(Double energyKcal) {
        this.energyKcal = energyKcal;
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

    public Double getSugar() {
        return sugar;
    }

    public void setSugar(Double sugar) {
        this.sugar = sugar;
    }

    public Double getCalcium() {
        return calcium;
    }

    public void setCalcium(Double calcium) {
        this.calcium = calcium;
    }

    public Double getIron() {
        return iron;
    }

    public void setIron(Double iron) {
        this.iron = iron;
    }

    public Double getMagnesium() {
        return magnesium;
    }

    public void setMagnesium(Double magnesium) {
        this.magnesium = magnesium;
    }

    public Double getPhosphorus() {
        return phosphorus;
    }

    public void setPhosphorus(Double phosphorus) {
        this.phosphorus = phosphorus;
    }

    public Double getPotassium() {
        return potassium;
    }

    public void setPotassium(Double potassium) {
        this.potassium = potassium;
    }

    public Double getSodium() {
        return sodium;
    }

    public void setSodium(Double sodium) {
        this.sodium = sodium;
    }

    public Double getZinc() {
        return zinc;
    }

    public void setZinc(Double zinc) {
        this.zinc = zinc;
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

    public Double getVitaminE() {
        return vitaminE;
    }

    public void setVitaminE(Double vitaminE) {
        this.vitaminE = vitaminE;
    }

    public Double getVitaminK() {
        return vitaminK;
    }

    public void setVitaminK(Double vitaminK) {
        this.vitaminK = vitaminK;
    }

    public Double getVitaminB12() {
        return vitaminB12;
    }

    public void setVitaminB12(Double vitaminB12) {
        this.vitaminB12 = vitaminB12;
    }

    public Double getFolate() {
        return folate;
    }

    public void setFolate(Double folate) {
        this.folate = folate;
    }

    public Double getNiacin() {
        return niacin;
    }

    public void setNiacin(Double niacin) {
        this.niacin = niacin;
    }

    public Double getRiboflavin() {
        return riboflavin;
    }

    public void setRiboflavin(Double riboflavin) {
        this.riboflavin = riboflavin;
    }

    public Double getThiamine() {
        return thiamine;
    }

    public void setThiamine(Double thiamine) {
        this.thiamine = thiamine;
    }

    public Double getVitaminB6() {
        return vitaminB6;
    }

    public void setVitaminB6(Double vitaminB6) {
        this.vitaminB6 = vitaminB6;
    }

    public Double getCopper() {
        return copper;
    }

    public void setCopper(Double copper) {
        this.copper = copper;
    }

    public Double getManganese() {
        return manganese;
    }

    public void setManganese(Double manganese) {
        this.manganese = manganese;
    }

    public Double getSelenium() {
        return selenium;
    }

    public void setSelenium(Double selenium) {
        this.selenium = selenium;
    }

    public Double getCholesterol() {
        return cholesterol;
    }

    public void setCholesterol(Double cholesterol) {
        this.cholesterol = cholesterol;
    }

    public Double getSaturatedFat() {
        return saturatedFat;
    }

    public void setSaturatedFat(Double saturatedFat) {
        this.saturatedFat = saturatedFat;
    }

    public Double getMonounsaturatedFat() {
        return monounsaturatedFat;
    }

    public void setMonounsaturatedFat(Double monounsaturatedFat) {
        this.monounsaturatedFat = monounsaturatedFat;
    }

    public Double getPolyunsaturatedFat() {
        return polyunsaturatedFat;
    }

    public void setPolyunsaturatedFat(Double polyunsaturatedFat) {
        this.polyunsaturatedFat = polyunsaturatedFat;
    }

    public Double getAlcohol() {
        return alcohol;
    }

    public void setAlcohol(Double alcohol) {
        this.alcohol = alcohol;
    }
}
