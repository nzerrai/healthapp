package com.healthapp.adapter.inbound.batch.ciqual;

import com.healthapp.adapter.outbound.datasource.ciqual.dto.CiqualFoodRow;
import com.healthapp.adapter.outbound.datasource.ciqual.mapper.CiqualFoodMapper;
import com.healthapp.domain.model.Food;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Spring Batch ItemProcessor for Ciqual data source.
 * Transforms Ciqual DTO to domain Food model.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 * AC#2: Normalisation et Mapping des Nutriments Ciqual
 */
@Component
public class CiqualItemProcessor implements ItemProcessor<CiqualFoodRow, Food> {

    private static final Logger logger = LoggerFactory.getLogger(CiqualItemProcessor.class);

    private final CiqualFoodMapper mapper;

    // Thread-safe counters for multi-threaded Spring Batch scenarios
    private final AtomicInteger processedCount = new AtomicInteger(0);
    private final AtomicInteger skippedCount = new AtomicInteger(0);

    public CiqualItemProcessor(CiqualFoodMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * Process a Ciqual food row and convert to domain Food.
     * AC#2: Minimum 95% of records must have at least one nutrient mapped.
     * Returns null to skip items that don't meet validation criteria.
     */
    @Override
    public Food process(CiqualFoodRow row) throws Exception {
        // Convert DTO to domain
        Food food = mapper.toDomainFood(row);

        // Validation: AC#2 requires at least one nutrient (for ≥95% of records)
        if (food.getNutrients() == null || food.getNutrients().isEmpty()) {
            logger.warn("Skipping food '{}' - no nutrients mapped (Ciqual code: {})",
                row.getFoodName(), row.getCiqualCode());
            skippedCount.incrementAndGet();
            return null; // Skip this item
        }

        // Validation: Food must have a name
        if (food.getName() == null || food.getName().isEmpty()) {
            logger.warn("Skipping food with no name (Ciqual code: {})", row.getCiqualCode());
            skippedCount.incrementAndGet();
            return null; // Skip this item
        }

        int processed = processedCount.incrementAndGet();

        if (processed % 500 == 0) {
            logger.info("Processing progress: {} foods processed, {} skipped", processed, skippedCount.get());
        }

        return food;
    }

    /**
     * Get count of processed items (for logging/metrics).
     */
    public int getProcessedCount() {
        return processedCount.get();
    }

    /**
     * Get count of skipped items (for logging/metrics).
     */
    public int getSkippedCount() {
        return skippedCount.get();
    }
}
