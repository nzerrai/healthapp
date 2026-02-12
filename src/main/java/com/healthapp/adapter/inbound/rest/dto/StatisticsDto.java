package com.healthapp.adapter.inbound.rest.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO for extraction statistics response
 * Story 2.4: Extraction Data API
 */
public class StatisticsDto {

    @JsonProperty("totalFoods")
    private long totalFoods;

    @JsonProperty("foodsBySource")
    private Map<String, Long> foodsBySource;

    @JsonProperty("qualityMetrics")
    private QualityMetrics qualityMetrics;

    @JsonProperty("deduplicationStats")
    private DeduplicationStats deduplicationStats;

    @JsonProperty("lastExtractionDate")
    private LocalDateTime lastExtractionDate;

    // Default constructor
    public StatisticsDto() {
    }

    // Full constructor
    public StatisticsDto(long totalFoods, Map<String, Long> foodsBySource,
                         QualityMetrics qualityMetrics, DeduplicationStats deduplicationStats,
                         LocalDateTime lastExtractionDate) {
        this.totalFoods = totalFoods;
        this.foodsBySource = foodsBySource;
        this.qualityMetrics = qualityMetrics;
        this.deduplicationStats = deduplicationStats;
        this.lastExtractionDate = lastExtractionDate;
    }

    // Getters and Setters
    public long getTotalFoods() {
        return totalFoods;
    }

    public void setTotalFoods(long totalFoods) {
        this.totalFoods = totalFoods;
    }

    public Map<String, Long> getFoodsBySource() {
        return foodsBySource;
    }

    public void setFoodsBySource(Map<String, Long> foodsBySource) {
        this.foodsBySource = foodsBySource;
    }

    public QualityMetrics getQualityMetrics() {
        return qualityMetrics;
    }

    public void setQualityMetrics(QualityMetrics qualityMetrics) {
        this.qualityMetrics = qualityMetrics;
    }

    public DeduplicationStats getDeduplicationStats() {
        return deduplicationStats;
    }

    public void setDeduplicationStats(DeduplicationStats deduplicationStats) {
        this.deduplicationStats = deduplicationStats;
    }

    public LocalDateTime getLastExtractionDate() {
        return lastExtractionDate;
    }

    public void setLastExtractionDate(LocalDateTime lastExtractionDate) {
        this.lastExtractionDate = lastExtractionDate;
    }

    /**
     * Nested class for quality metrics
     */
    public static class QualityMetrics {

        @JsonProperty("energyCoverage")
        private int energyCoverage;

        @JsonProperty("nutrientCoverage")
        private int nutrientCoverage;

        public QualityMetrics() {
        }

        public QualityMetrics(int energyCoverage, int nutrientCoverage) {
            this.energyCoverage = energyCoverage;
            this.nutrientCoverage = nutrientCoverage;
        }

        public int getEnergyCoverage() {
            return energyCoverage;
        }

        public void setEnergyCoverage(int energyCoverage) {
            this.energyCoverage = energyCoverage;
        }

        public int getNutrientCoverage() {
            return nutrientCoverage;
        }

        public void setNutrientCoverage(int nutrientCoverage) {
            this.nutrientCoverage = nutrientCoverage;
        }
    }

    /**
     * Nested class for deduplication statistics
     */
    public static class DeduplicationStats {

        @JsonProperty("duplicatesDetected")
        private int duplicatesDetected;

        @JsonProperty("merged")
        private int merged;

        @JsonProperty("totalUnique")
        private long totalUnique;

        public DeduplicationStats() {
        }

        public DeduplicationStats(int duplicatesDetected, int merged, long totalUnique) {
            this.duplicatesDetected = duplicatesDetected;
            this.merged = merged;
            this.totalUnique = totalUnique;
        }

        public int getDuplicatesDetected() {
            return duplicatesDetected;
        }

        public void setDuplicatesDetected(int duplicatesDetected) {
            this.duplicatesDetected = duplicatesDetected;
        }

        public int getMerged() {
            return merged;
        }

        public void setMerged(int merged) {
            this.merged = merged;
        }

        public long getTotalUnique() {
            return totalUnique;
        }

        public void setTotalUnique(long totalUnique) {
            this.totalUnique = totalUnique;
        }
    }
}
