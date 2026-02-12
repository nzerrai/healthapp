package com.healthapp.adapter.outbound.datasource.pfaf.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * DTO for PFAF search response from API.
 * Story 1.6: PFAF Source Adapter
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PfafSearchResponse {

    private List<PfafPlantResponse> plants;
    private Integer totalResults;
    private Integer currentPage;
    private Integer totalPages;

    // Constructors
    public PfafSearchResponse() {
    }

    public PfafSearchResponse(List<PfafPlantResponse> plants, Integer totalResults,
                             Integer currentPage, Integer totalPages) {
        this.plants = plants;
        this.totalResults = totalResults;
        this.currentPage = currentPage;
        this.totalPages = totalPages;
    }

    // Getters and Setters
    public List<PfafPlantResponse> getPlants() {
        return plants;
    }

    public void setPlants(List<PfafPlantResponse> plants) {
        this.plants = plants;
    }

    public Integer getTotalResults() {
        return totalResults;
    }

    public void setTotalResults(Integer totalResults) {
        this.totalResults = totalResults;
    }

    public Integer getCurrentPage() {
        return currentPage;
    }

    public void setCurrentPage(Integer currentPage) {
        this.currentPage = currentPage;
    }

    public Integer getTotalPages() {
        return totalPages;
    }

    public void setTotalPages(Integer totalPages) {
        this.totalPages = totalPages;
    }
}
