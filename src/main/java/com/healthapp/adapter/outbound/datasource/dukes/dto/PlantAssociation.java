package com.healthapp.adapter.outbound.datasource.dukes.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * DTO for plant association data in Duke's API.
 * Represents a plant that contains a specific compound.
 * Story 1.6: Duke's Source Adapter
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlantAssociation {

    private String scientificName;      // Urtica dioica
    private String commonName;          // Stinging Nettle (optional)
    private Double concentration;       // mg per 100g
    private String unit;                // mg, %
    private List<String> references;    // PMID or DOI

    // Constructors
    public PlantAssociation() {
    }

    public PlantAssociation(String scientificName, String commonName, Double concentration,
                           String unit, List<String> references) {
        this.scientificName = scientificName;
        this.commonName = commonName;
        this.concentration = concentration;
        this.unit = unit;
        this.references = references;
    }

    // Getters and Setters
    public String getScientificName() {
        return scientificName;
    }

    public void setScientificName(String scientificName) {
        this.scientificName = scientificName;
    }

    public String getCommonName() {
        return commonName;
    }

    public void setCommonName(String commonName) {
        this.commonName = commonName;
    }

    public Double getConcentration() {
        return concentration;
    }

    public void setConcentration(Double concentration) {
        this.concentration = concentration;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public List<String> getReferences() {
        return references;
    }

    public void setReferences(List<String> references) {
        this.references = references;
    }
}
