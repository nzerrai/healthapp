package com.healthapp.adapter.outbound.datasource.canadian.processor;

import com.healthapp.adapter.outbound.datasource.canadian.dto.CofidFoodResponse;
import com.healthapp.adapter.outbound.datasource.canadian.mapper.CofidFoodMapper;
import com.healthapp.domain.model.Food;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Spring Batch ItemProcessor for CoFID (UK Food Standards Authority) foods.
 * Converts CofidFoodResponse DTOs to domain Food objects.
 *
 * Story 1.5: CNF & CoFID Adapters - AC#1, AC#3
 *
 * Responsibilities:
 * - Validate CoFID food responses have required data
 * - Map DTOs to domain Food objects using CofidFoodMapper
 * - Track processing statistics (processed, skipped, written)
 * - Log progress every 500 items for monitoring
 * - Return null to skip invalid foods (Spring Batch behavior)
 */
@Component
public class CofidFoodProcessor implements ItemProcessor<CofidFoodResponse, Food> {

    private static final Logger logger = LoggerFactory.getLogger(CofidFoodProcessor.class);
    private static final int LOG_FREQUENCY = 500;

    private final CofidFoodMapper foodMapper;
    private final AtomicInteger processedCount = new AtomicInteger(0);
    private final AtomicInteger skippedCount = new AtomicInteger(0);
    private final AtomicInteger writtenCount = new AtomicInteger(0);

    public CofidFoodProcessor(CofidFoodMapper foodMapper) {
        this.foodMapper = foodMapper;
    }

    /**
     * Process a single CoFID food record.
     * Maps DTO to domain Food, validates, and returns for persistence.
     * Returns null to skip invalid foods.
     *
     * @param cofidFood CoFID food response from CSV
     * @return Food domain object if valid, null to skip
     */
    @Override
    public Food process(CofidFoodResponse cofidFood) {
        int currentCount = processedCount.incrementAndGet();

        try {
            // Map DTO to domain Food
            Food food = foodMapper.toDomainFood(cofidFood);

            // Validate using AC#3 criteria
            if (foodMapper.isValid(food)) {
                writtenCount.incrementAndGet();

                // Log progress every LOG_FREQUENCY items
                if (currentCount % LOG_FREQUENCY == 0) {
                    logger.info("Processed {} foods from CoFID (written: {}, skipped: {})",
                            currentCount, writtenCount.get(), skippedCount.get());
                }

                return food;
            } else {
                skippedCount.incrementAndGet();

                logger.debug("Skipped invalid CoFID food: {} (missing required data)",
                        cofidFood.getFoodName());

                return null;  // Skip this item
            }
        } catch (Exception e) {
            skippedCount.incrementAndGet();

            logger.warn("Error processing CoFID food '{}': {}",
                    cofidFood.getFoodName(), e.getMessage());

            return null;  // Skip on error
        }
    }

    /**
     * Get total foods processed.
     */
    public int getProcessedCount() {
        return processedCount.get();
    }

    /**
     * Get total foods skipped due to validation failure.
     */
    public int getSkippedCount() {
        return skippedCount.get();
    }

    /**
     * Get total foods written to database.
     */
    public int getWrittenCount() {
        return writtenCount.get();
    }

    /**
     * Reset all statistics counters.
     * Useful for batch re-runs or testing.
     */
    public void resetStatistics() {
        processedCount.set(0);
        skippedCount.set(0);
        writtenCount.set(0);

        logger.debug("Statistics counters reset");
    }

    /**
     * Log final processing summary.
     * Called at end of batch job.
     */
    public void logFinalSummary() {
        logger.info("CoFID ingestion complete: {} processed, {} written, {} skipped",
                processedCount.get(), writtenCount.get(), skippedCount.get());
    }
}
