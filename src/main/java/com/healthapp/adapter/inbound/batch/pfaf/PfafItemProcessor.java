package com.healthapp.adapter.inbound.batch.pfaf;

import com.healthapp.adapter.outbound.datasource.pfaf.dto.PfafPlantResponse;
import com.healthapp.adapter.outbound.datasource.pfaf.mapper.PfafFoodMapper;
import com.healthapp.domain.model.Food;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Spring Batch ItemProcessor for PFAF data source.
 * Transforms PFAF PlantResponse DTO to domain Food model with validation.
 * Story 1.6: PFAF Source Adapter
 */
@Component
public class PfafItemProcessor implements ItemProcessor<PfafPlantResponse, Food> {

    private static final Logger logger = LoggerFactory.getLogger(PfafItemProcessor.class);

    private final PfafFoodMapper mapper;

    // Thread-safe counters for multi-threaded Spring Batch scenarios
    private final AtomicInteger processedCount = new AtomicInteger(0);
    private final AtomicInteger skippedCount = new AtomicInteger(0);

    public PfafItemProcessor(PfafFoodMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * Process a PFAF plant response and convert to domain Food.
     * AC#3: Validation requires:
     * - 100% have botanical names (scientific + common)
     * - Minimum 3 phytochemicals per plant
     *
     * Returns null to skip items that don't meet validation criteria.
     */
    @Override
    public Food process(PfafPlantResponse plant) throws Exception {
        // Validation: AC#3 requires botanical names and min 3 phytochemicals
        if (!mapper.isValid(plant)) {
            logger.warn("Skipping PFAF plant '{}' - validation failed (missing names or phytochemicals)",
                plant != null ? plant.getCommonName() : "null");
            skippedCount.incrementAndGet();
            return null; // Skip this item
        }

        // Convert DTO to domain
        Food food = mapper.toDomainFood(plant);

        int processed = processedCount.incrementAndGet();

        if (processed % 500 == 0) {
            logger.info("PFAF processing progress: {} plants processed, {} skipped",
                processed, skippedCount.get());
        }

        logger.debug("Processed PFAF plant '{}' ({}): {} phytochemicals",
            plant.getCommonName(), plant.getScientificName(),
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
