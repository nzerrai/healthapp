package com.healthapp.adapter.outbound.datasource.dukes.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * DTO for Duke's compound response from API.
 * Story 1.6: Duke's Source Adapter
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class DukesCompoundResponse {

    private Long id;
    private String compoundName;        // Quercetin
    private String chemicalFormula;     // C15H10O7
    private String activity;            // Antioxidant, Anti-inflammatory
    private List<PlantAssociation> plants; // Plants containing this compound

    // Constructors
    public DukesCompoundResponse() {
    }

    public DukesCompoundResponse(Long id, String compoundName, String chemicalFormula,
                                String activity, List<PlantAssociation> plants) {
        this.id = id;
        this.compoundName = compoundName;
        this.chemicalFormula = chemicalFormula;
        this.activity = activity;
        this.plants = plants;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCompoundName() {
        return compoundName;
    }

    public void setCompoundName(String compoundName) {
        this.compoundName = compoundName;
    }

    public String getChemicalFormula() {
        return chemicalFormula;
    }

    public void setChemicalFormula(String chemicalFormula) {
        this.chemicalFormula = chemicalFormula;
    }

    public String getActivity() {
        return activity;
    }

    public void setActivity(String activity) {
        this.activity = activity;
    }

    public List<PlantAssociation> getPlants() {
        return plants;
    }

    public void setPlants(List<PlantAssociation> plants) {
        this.plants = plants;
    }
}
