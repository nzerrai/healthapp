package com.healthapp.adapter.outbound.datasource.pfaf.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * DTO for PFAF phytochemical data.
 * Story 1.6: PFAF Source Adapter
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PfafPhytochemicalData {

    private String name;                // Beta-carotene
    private Double amount;              // 5.2
    private String unit;                // mg
    private String benefitType;         // antioxidant
    private String potencyLevel;        // high/medium/low
    private List<String> references;    // ["PMID:12345678"]

    // Constructors
    public PfafPhytochemicalData() {
    }

    public PfafPhytochemicalData(String name, Double amount, String unit, String benefitType,
                                 String potencyLevel, List<String> references) {
        this.name = name;
        this.amount = amount;
        this.unit = unit;
        this.benefitType = benefitType;
        this.potencyLevel = potencyLevel;
        this.references = references;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getBenefitType() {
        return benefitType;
    }

    public void setBenefitType(String benefitType) {
        this.benefitType = benefitType;
    }

    public String getPotencyLevel() {
        return potencyLevel;
    }

    public void setPotencyLevel(String potencyLevel) {
        this.potencyLevel = potencyLevel;
    }

    public List<String> getReferences() {
        return references;
    }

    public void setReferences(List<String> references) {
        this.references = references;
    }
}
