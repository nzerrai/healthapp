package com.healthapp.adapter.outbound.datasource.canadian.processor;

import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.DeduplicationStrategyPort;
import com.healthapp.domain.port.outbound.DuplicateDetectionPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Spring Batch ItemProcessor for deduplicating foods across CNF and CoFID sources.
 * Runs after both CSV readers to detect and resolve duplicate food records.
 * Story 1.5: CNF & CoFID Adapters - AC#2
 */
@Component
public class DeduplicationItemProcessor implements ItemProcessor<Food, Food> {

    private static final Logger logger = LoggerFactory.getLogger(DeduplicationItemProcessor.class);

    private final DuplicateDetectionPort duplicateDetector;
    private final DeduplicationStrategyPort preferenceStrategy;
    private final Map<String, Food> foodCache = new HashMap<>();
    private final AtomicInteger deduplicatedCount = new AtomicInteger(0);

    public DeduplicationItemProcessor(DuplicateDetectionPort duplicateDetector, DeduplicationStrategyPort preferenceStrategy) {
        this.duplicateDetector = duplicateDetector;
        this.preferenceStrategy = preferenceStrategy;
    }

    /**
     * Process a food record: check against cached foods for duplicates and resolve.
     * If duplicate found, applies preference strategy to select canonical food.
     * If not duplicate, caches and passes through.
     *
     * @param food Food to process
     * @return Canonical Food (either original or merged with preferred source), or null if skipped
     */
    @Override
    public Food process(Food food) {
        if (food == null || food.getName() == null) {
            return null;
        }

        // Check for duplicates with previously cached foods
        for (Food cachedFood : foodCache.values()) {
            // Only check cross-source duplicates (AC#2 requirement)
            if (!food.getSource().equals(cachedFood.getSource())) {
                double similarity = duplicateDetector.computeSimilarity(
                    food.getName(),
                    cachedFood.getName()
                );

                // If similarity above threshold (0.85 per story notes)
                if (similarity >= 0.85) {
                    logger.debug(
                        "Duplicate detected: '{}' ({}) vs '{}' ({}) - similarity: {:.2f}",
                        food.getName(), food.getSource(),
                        cachedFood.getName(), cachedFood.getSource(),
                        similarity
                    );

                    // Apply preference strategy to select canonical food
                    Food canonical = preferenceStrategy.selectCanonicalFood(food, cachedFood);

                    // Merge nutrient data from both sources
                    if (!canonical.equals(food)) {
                        // Preferred source is cachedFood - merge nutrients from food
                        mergeNutrients(canonical, food);
                    } else {
                        // Preferred source is food - merge nutrients from cachedFood
                        mergeNutrients(canonical, cachedFood);
                    }

                    deduplicatedCount.incrementAndGet();
                    logger.info(
                        "Deduplication resolved: Using {} source (similarity: {:.2f})",
                        canonical.getSource(), similarity
                    );

                    // Update cache with merged food
                    foodCache.put(canonical.getName().toLowerCase(), canonical);
                    return canonical;
                }
            }
        }

        // No duplicate found - cache and pass through
        foodCache.put(food.getName().toLowerCase(), food);
        return food;
    }

    /**
     * Merge nutrient data from source food into canonical food.
     * Only add nutrients from source if canonical doesn't have them.
     *
     * @param canonical Target food to merge into
     * @param source Source food to merge from
     */
    private void mergeNutrients(Food canonical, Food source) {
        if (canonical.getNutrients() == null || source.getNutrients() == null) {
            return;
        }

        source.getNutrients().forEach(sourceNutrient -> {
            boolean exists = canonical.getNutrients().stream()
                .anyMatch(cn -> cn.getNutrient().getInfoodsCode()
                    .equals(sourceNutrient.getNutrient().getInfoodsCode()));

            if (!exists) {
                canonical.getNutrients().add(sourceNutrient);
                logger.debug(
                    "Merged nutrient {} from {} into {}",
                    sourceNutrient.getNutrient().getInfoodsCode(),
                    source.getSource(),
                    canonical.getName()
                );
            }
        });
    }

    /**
     * Get total number of foods deduplicated.
     */
    public int getDeduplicatedCount() {
        return deduplicatedCount.get();
    }

    /**
     * Reset statistics.
     */
    public void resetStatistics() {
        deduplicatedCount.set(0);
        foodCache.clear();
    }
}
