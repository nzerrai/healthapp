package com.healthapp.adapter.outbound.datasource.pfaf.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * DTO for PFAF plant response from API.
 * Story 1.6: PFAF Source Adapter
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PfafPlantResponse {

    private Long id;
    private String scientificName;      // Urtica dioica
    private String commonName;          // Stinging Nettle
    private String description;
    private List<String> traditionalUses;
    private List<String> medicinalProperties;
    private List<PfafPhytochemicalData> phytochemicals;

    // Constructors
    public PfafPlantResponse() {
    }

    public PfafPlantResponse(Long id, String scientificName, String commonName, String description,
                            List<String> traditionalUses, List<String> medicinalProperties,
                            List<PfafPhytochemicalData> phytochemicals) {
        this.id = id;
        this.scientificName = scientificName;
        this.commonName = commonName;
        this.description = description;
        this.traditionalUses = traditionalUses;
        this.medicinalProperties = medicinalProperties;
        this.phytochemicals = phytochemicals;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getTraditionalUses() {
        return traditionalUses;
    }

    public void setTraditionalUses(List<String> traditionalUses) {
        this.traditionalUses = traditionalUses;
    }

    public List<String> getMedicinalProperties() {
        return medicinalProperties;
    }

    public void setMedicinalProperties(List<String> medicinalProperties) {
        this.medicinalProperties = medicinalProperties;
    }

    public List<PfafPhytochemicalData> getPhytochemicals() {
        return phytochemicals;
    }

    public void setPhytochemicals(List<PfafPhytochemicalData> phytochemicals) {
        this.phytochemicals = phytochemicals;
    }
}
