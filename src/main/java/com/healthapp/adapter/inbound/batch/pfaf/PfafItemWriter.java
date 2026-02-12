package com.healthapp.adapter.inbound.batch.pfaf;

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
 * Spring Batch ItemWriter for PFAF data source.
 * Persists domain Food models to database with cascaded phytochemicals.
 * Story 1.6: PFAF Source Adapter
 */
@Component
public class PfafItemWriter implements ItemWriter<Food> {

    private static final Logger logger = LoggerFactory.getLogger(PfafItemWriter.class);

    private final FoodRepository foodRepository;

    // Thread-safe counter for multi-threaded Spring Batch scenarios
    private final AtomicInteger writtenCount = new AtomicInteger(0);

    public PfafItemWriter(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    /**
     * Write a chunk of Food items to the database.
     * AC#3: Minimum 7,000 PFAF plants must be extracted.
     * AC#3: 100% have botanical names and ≥3 phytochemicals per plant.
     *
     * @throws Exception if persistence fails
     */
    @Override
    @Transactional
    public void write(Chunk<? extends Food> chunk) throws Exception {
        for (Food food : chunk) {
            try {
                // Save food with cascaded phytochemicals
                foodRepository.save(food);
                int written = writtenCount.incrementAndGet();

                if (written % 500 == 0) {
                    logger.info("Write progress: {} PFAF plants persisted", written);
                }

            } catch (Exception e) {
                logger.error("Failed to save PFAF food '{}' (source: {}): {}",
                    food.getName(), food.getSource(), e.getMessage());
                // Re-throw to let Spring Batch handle the error
                throw e;
            }
        }

        logger.debug("Chunk written: {} PFAF foods", chunk.size());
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
