package com.healthapp.domain.model;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Pure domain model for extraction statistics
 */
public class ExtractionStats {
    private final long totalFoods;
    private final Map<String, Long> foodsBySource;
    private final QualityMetrics qualityMetrics;
    private final DeduplicationStats deduplicationStats;
    private final LocalDateTime lastExtractionDate;

    public ExtractionStats(long totalFoods, Map<String, Long> foodsBySource,
                          QualityMetrics qualityMetrics, DeduplicationStats deduplicationStats,
                          LocalDateTime lastExtractionDate) {
        this.totalFoods = totalFoods;
        this.foodsBySource = foodsBySource;
        this.qualityMetrics = qualityMetrics;
        this.deduplicationStats = deduplicationStats;
        this.lastExtractionDate = lastExtractionDate;
    }

    // Getters
    public long getTotalFoods() { return totalFoods; }
    public Map<String, Long> getFoodsBySource() { return foodsBySource; }
    public QualityMetrics getQualityMetrics() { return qualityMetrics; }
    public DeduplicationStats getDeduplicationStats() { return deduplicationStats; }
    public LocalDateTime getLastExtractionDate() { return lastExtractionDate; }

    /**
     * Quality metrics for extraction
     */
    public static class QualityMetrics {
        private final int energyCoverage;
        private final int nutrientCoverage;

        public QualityMetrics(int energyCoverage, int nutrientCoverage) {
            this.energyCoverage = energyCoverage;
            this.nutrientCoverage = nutrientCoverage;
        }

        public int getEnergyCoverage() { return energyCoverage; }
        public int getNutrientCoverage() { return nutrientCoverage; }
    }

    /**
     * Deduplication statistics
     */
    public static class DeduplicationStats {
        private final int duplicatesDetected;
        private final int merged;
        private final long totalUnique;

        public DeduplicationStats(int duplicatesDetected, int merged, long totalUnique) {
            this.duplicatesDetected = duplicatesDetected;
            this.merged = merged;
            this.totalUnique = totalUnique;
        }

        public int getDuplicatesDetected() { return duplicatesDetected; }
        public int getMerged() { return merged; }
        public long getTotalUnique() { return totalUnique; }
    }
}
