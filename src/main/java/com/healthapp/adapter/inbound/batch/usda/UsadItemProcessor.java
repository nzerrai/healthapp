package com.healthapp.adapter.inbound.batch.usda;

import com.healthapp.adapter.outbound.datasource.usda.dto.UsadFoodResponse;
import com.healthapp.adapter.outbound.datasource.usda.mapper.UsadFoodMapper;
import com.healthapp.domain.model.Food;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Spring Batch ItemProcessor for USDA data source.
 * Transforms USDA DTO to domain Food model with validation.
 * Story 1.4: USDA FoodData Central Source Adapter - AC#2, AC#3
 */
@Component
public class UsadItemProcessor implements ItemProcessor<UsadFoodResponse, Food> {

    private static final Logger logger = LoggerFactory.getLogger(UsadItemProcessor.class);

    private final UsadFoodMapper mapper;

    // Thread-safe counters for multi-threaded Spring Batch scenarios
    private final AtomicInteger processedCount = new AtomicInteger(0);
    private final AtomicInteger skippedCount = new AtomicInteger(0);

    public UsadItemProcessor(UsadFoodMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * Process a USDA food response and convert to domain Food.
     * AC#3: Minimum 95% of records must have at least 5 nutrients mapped.
     * Returns null to skip items that don't meet validation criteria.
     */
    @Override
    public Food process(UsadFoodResponse usdaFood) throws Exception {
        // Convert DTO to domain
        Food food = mapper.toDomainFood(usdaFood);

        // Validation: AC#3 requires at least 5 nutrients (for ≥95% of records)
        if (!mapper.isValid(food)) {
            logger.warn("Skipping USDA food '{}' (FDC ID: {}) - validation failed",
                usdaFood.getDescription(), usdaFood.getFdcId());
            skippedCount.incrementAndGet();
            return null; // Skip this item
        }

        int processed = processedCount.incrementAndGet();

        if (processed % 500 == 0) {
            logger.info("Processing progress: {} foods processed, {} skipped", processed, skippedCount.get());
        }

        logger.debug("Processed USDA food '{}' (FDC ID: {}): {} nutrients, {} phytochemicals",
            food.getName(), usdaFood.getFdcId(),
            food.getNutrients() != null ? food.getNutrients().size() : 0,
            food.getPhytochemicals() != null ? food.getPhytochemicals().size() : 0);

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

    /**
     * Reset counters (for testing).
     */
    public void resetCounters() {
        processedCount.set(0);
        skippedCount.set(0);
    }
}
