package com.healthapp.adapter.inbound.batch.usda;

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
 * Spring Batch ItemWriter for USDA data source.
 * Persists domain Food models to database with cascaded nutrients and phytochemicals.
 * Story 1.4: USDA FoodData Central Source Adapter - AC#3
 */
@Component
public class UsadItemWriter implements ItemWriter<Food> {

    private static final Logger logger = LoggerFactory.getLogger(UsadItemWriter.class);

    private final FoodRepository foodRepository;

    // Thread-safe counter for multi-threaded Spring Batch scenarios
    private final AtomicInteger writtenCount = new AtomicInteger(0);

    public UsadItemWriter(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    /**
     * Write a chunk of Food items to the database.
     * AC#3: Minimum 7,000 foods must be extracted.
     * AC#3: ≥95% of records must have at least 5 nutrients.
     * AC#3: All records have valid extraction_date, source, and name fields.
     *
     * @throws Exception if persistence fails
     */
    @Override
    @Transactional
    public void write(Chunk<? extends Food> chunk) throws Exception {
        for (Food food : chunk) {
            try {
                // Save food with cascaded nutrients and phytochemicals
                foodRepository.save(food);
                int written = writtenCount.incrementAndGet();

                if (written % 500 == 0) {
                    logger.info("Write progress: {} USDA foods persisted", written);
                }

            } catch (Exception e) {
                logger.error("Failed to save USDA food '{}' (source: {}): {}",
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

    /**
     * Reset counter (for testing).
     */
    public void resetCounter() {
        writtenCount.set(0);
    }
}
