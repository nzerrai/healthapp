package com.healthapp.adapter.inbound.batch.dukes;

import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.FoodRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Spring Batch ItemWriter for Duke's data source.
 * Persists domain Food models to database with cascaded phytochemicals.
 * Note: Handles variable-length lists of Foods (one compound → multiple plants).
 * Story 1.6: Duke's Source Adapter
 */
@Component
public class DukesItemWriter implements ItemWriter<List<Food>> {

    private static final Logger logger = LoggerFactory.getLogger(DukesItemWriter.class);

    private final FoodRepository foodRepository;

    // Thread-safe counter for multi-threaded Spring Batch scenarios
    private final AtomicInteger writtenCount = new AtomicInteger(0);

    public DukesItemWriter(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    /**
     * Write a chunk of Food lists to the database.
     * Each item is a list of Foods created from one compound (grouped by plant).
     * AC#3: Each plant must have ≥3 phytochemicals.
     *
     * @throws Exception if persistence fails
     */
    @Override
    @Transactional
    public void write(Chunk<? extends List<Food>> chunk) throws Exception {
        int chunkSize = 0;

        for (List<Food> foods : chunk) {
            if (foods == null || foods.isEmpty()) {
                continue;
            }

            for (Food food : foods) {
                try {
                    // Save food with cascaded phytochemicals
                    foodRepository.save(food);
                    int written = writtenCount.incrementAndGet();
                    chunkSize++;

                    if (written % 500 == 0) {
                        logger.info("Write progress: {} Duke's plants persisted", written);
                    }

                } catch (Exception e) {
                    logger.error("Failed to save Duke's food '{}' (source: {}): {}",
                        food.getName(), food.getSource(), e.getMessage());
                    // Re-throw to let Spring Batch handle the error
                    throw e;
                }
            }
        }

        logger.debug("Chunk written: {} Duke's foods", chunkSize);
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
