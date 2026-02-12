package com.healthapp.adapter.outbound.datasource.dukes.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * DTO for Duke's search response from API.
 * Story 1.6: Duke's Source Adapter
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class DukesSearchResponse {

    private List<DukesCompoundResponse> compounds;
    private Integer totalResults;
    private Integer currentPage;
    private Integer totalPages;

    // Constructors
    public DukesSearchResponse() {
    }

    public DukesSearchResponse(List<DukesCompoundResponse> compounds, Integer totalResults,
                              Integer currentPage, Integer totalPages) {
        this.compounds = compounds;
        this.totalResults = totalResults;
        this.currentPage = currentPage;
        this.totalPages = totalPages;
    }

    // Getters and Setters
    public List<DukesCompoundResponse> getCompounds() {
        return compounds;
    }

    public void setCompounds(List<DukesCompoundResponse> compounds) {
        this.compounds = compounds;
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
