package com.healthapp.adapter.inbound.batch.ciqual;

import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.FoodRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Spring Batch ItemWriter for Ciqual data source.
 * Persists domain Food models to database.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 * AC#3: Persistence dans `foods` et `food_nutrients`
 */
@Component
public class CiqualItemWriter implements ItemWriter<Food> {

    private static final Logger logger = LoggerFactory.getLogger(CiqualItemWriter.class);

    private final FoodRepository foodRepository;

    // Thread-safe counter for multi-threaded Spring Batch scenarios
    private final AtomicInteger writtenCount = new AtomicInteger(0);

    public CiqualItemWriter(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    /**
     * Write a chunk of Food items to the database.
     * AC#3: Minimum 3,000 aliments must be extracted (sur 3,484 Ciqual 2025).
     * AC#3: 100% of records must have name, source, extraction_date valid.
     * AC#3: ≥95% of records must have at least one nutrient.
     *
     * @throws Exception if persistence fails
     */
    @Override
    @Transactional
    public void write(Chunk<? extends Food> chunk) throws Exception {
        for (Food food : chunk) {
            try {
                // Save food with cascaded nutrients
                foodRepository.save(food);
                int written = writtenCount.incrementAndGet();

                if (written % 500 == 0) {
                    logger.info("Write progress: {} foods persisted", written);
                }

            } catch (Exception e) {
                logger.error("Failed to save food '{}' (source: {}): {}",
                    food.getName(), food.getSource(), e.getMessage());
                // Re-throw to let Spring Batch handle the error
                throw e;
            }
        }

        logger.debug("Chunk written: {} foods", chunk.size());
    }

    /**
     * Get count of written items (for logging/metrics).
     */
    public int getWrittenCount() {
        return writtenCount.get();
    }
}
