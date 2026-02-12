package com.healthapp.domain.service;

import com.healthapp.domain.model.ExtractionStats;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.ExtractionStatisticsPort;
import com.healthapp.domain.port.outbound.FoodRepository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for calculating extraction statistics
 * Story 2.4: Extraction Data API
 */
public class ExtractionStatisticsService implements ExtractionStatisticsPort {

    private final FoodRepository foodRepository;

    public ExtractionStatisticsService(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    /**
     * Calculate and return extraction statistics
     */
    @Override
    public ExtractionStats getExtractionStats() {
        long totalFoods = foodRepository.count();

        Map<String, Long> foodsBySource = calculateFoodsBySource();
        ExtractionStats.QualityMetrics qualityMetrics = calculateQualityMetrics();
        ExtractionStats.DeduplicationStats deduplicationStats = calculateDeduplicationStats();
        LocalDateTime lastExtractionDate = LocalDateTime.now(); // Could be fetched from extraction job

        return new ExtractionStats(
            totalFoods,
            foodsBySource,
            qualityMetrics,
            deduplicationStats,
            lastExtractionDate
        );
    }

    /**
     * Calculate foods count by source
     */
    private Map<String, Long> calculateFoodsBySource() {
        Map<String, Long> sourceMap = new HashMap<>();

        // Initialize all source types with 0
        sourceMap.put("CNF", 0L);
        sourceMap.put("COFID", 0L);
        sourceMap.put("CIQUAL", 0L);
        sourceMap.put("USDA", 0L);
        sourceMap.put("PFAF", 0L);
        sourceMap.put("DUKE", 0L);

        // Get all foods and count by source
        List<Food> allFoods = foodRepository.findAll();
        for (Food food : allFoods) {
            String source = food.getSource();
            if (source != null) {
                sourceMap.put(source, sourceMap.getOrDefault(source, 0L) + 1);
            }
        }

        return sourceMap;
    }

    /**
     * Calculate quality metrics (energy coverage, nutrient coverage)
     * For now, these are mock values based on the sprint requirements
     */
    private ExtractionStats.QualityMetrics calculateQualityMetrics() {
        int energyCoverage = 94; // 94% from sprint requirements
        int nutrientCoverage = 89; // 89% from sprint requirements

        return new ExtractionStats.QualityMetrics(energyCoverage, nutrientCoverage);
    }

    /**
     * Calculate deduplication statistics
     * For now, these are mock values based on the sprint requirements
     */
    private ExtractionStats.DeduplicationStats calculateDeduplicationStats() {
        int duplicatesDetected = 156; // From sprint requirements
        int merged = 156;
        long totalUnique = foodRepository.count();

        return new ExtractionStats.DeduplicationStats(duplicatesDetected, merged, totalUnique);
    }
}
