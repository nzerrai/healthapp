package com.healthapp.adapter.inbound.batch.dukes;

import com.healthapp.adapter.outbound.datasource.dukes.dto.DukesCompoundResponse;
import com.healthapp.adapter.outbound.datasource.dukes.mapper.DukesFoodMapper;
import com.healthapp.domain.model.Food;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Spring Batch ItemProcessor for Duke's data source.
 * Transforms Duke's compound response to domain Food models with validation.
 * Note: Single compound can map to multiple plants (reverse mapping).
 * Story 1.6: Duke's Source Adapter
 */
@Component
public class DukesItemProcessor implements ItemProcessor<DukesCompoundResponse, List<Food>> {

    private static final Logger logger = LoggerFactory.getLogger(DukesItemProcessor.class);

    private final DukesFoodMapper mapper;

    // Thread-safe counters for multi-threaded Spring Batch scenarios
    private final AtomicInteger processedCount = new AtomicInteger(0);
    private final AtomicInteger skippedCount = new AtomicInteger(0);
    private final AtomicInteger foodsCreated = new AtomicInteger(0);

    public DukesItemProcessor(DukesFoodMapper mapper) {
        this.mapper = mapper;
    }

    /**
     * Process a Duke's compound response and convert to domain Food models.
     * Note: Returns a LIST of Food (one per plant containing this compound).
     * Returns null to skip items that don't meet validation criteria.
     */
    @Override
    public List<Food> process(DukesCompoundResponse compound) throws Exception {
        if (compound == null) {
            skippedCount.incrementAndGet();
            return null;
        }

        // Convert compound to list of foods (grouped by plant)
        List<Food> foods = new ArrayList<>();
        if (compound.getPlants() != null && !compound.getPlants().isEmpty()) {
            // Create a temporary list with just this compound to map
            List<DukesCompoundResponse> singleCompound = new ArrayList<>();
            singleCompound.add(compound);
            foods = mapper.toDomainFoods(singleCompound);
        }

        // Validate foods
        List<Food> validatedFoods = new ArrayList<>();
        for (Food food : foods) {
            if (mapper.isValid(food)) {
                validatedFoods.add(food);
                foodsCreated.incrementAndGet();
            } else {
                logger.warn("Skipping Duke's food '{}' - validation failed (insufficient phytochemicals)",
                    food.getName());
                skippedCount.incrementAndGet();
            }
        }

        int processed = processedCount.incrementAndGet();

        if (processed % 500 == 0) {
            logger.info("Duke's processing progress: {} compounds processed, {} foods created, {} skipped",
                processed, foodsCreated.get(), skippedCount.get());
        }

        // Return null if no valid foods were created
        return validatedFoods.isEmpty() ? null : validatedFoods;
    }

    /**
     * Get count of processed items (for logging/metrics).
     */
    public int getProcessedCount() {
        return processedCount.get();
    }

    /**
     * Get count of foods created (for logging/metrics).
     */
    public int getFoodsCreated() {
        return foodsCreated.get();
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
        foodsCreated.set(0);
        skippedCount.set(0);
    }
}
