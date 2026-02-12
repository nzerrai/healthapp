package com.healthapp.adapter.outbound.datasource.canadian.writer;

import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.FoodRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Spring Batch ItemWriter for persisting processed foods.
 * Writes deduplicated Food objects to the database.
 * Story 1.5: CNF & CoFID Adapters - AC#2
 */
@Component
public class FoodItemWriter implements ItemWriter<Food> {

    private static final Logger logger = LoggerFactory.getLogger(FoodItemWriter.class);

    private final FoodRepository foodRepository;
    private final AtomicInteger foodsWritten = new AtomicInteger(0);
    private final AtomicInteger foodsFailed = new AtomicInteger(0);

    public FoodItemWriter(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    /**
     * Write a chunk of processed Food objects to the database.
     * Persists each food and tracks statistics.
     *
     * @param chunk Chunk of Food objects to persist
     */
    @Override
    public void write(Chunk<? extends Food> chunk) {
        for (Food food : chunk) {
            try {
                foodRepository.save(food);
                foodsWritten.incrementAndGet();
                logger.debug("Persisted food: {} ({})", food.getName(), food.getSource());
            } catch (Exception e) {
                foodsFailed.incrementAndGet();
                logger.error("Failed to persist food: {}", food.getName(), e);
            }
        }
    }

    /**
     * Get total number of foods written.
     */
    public int getFoodsWritten() {
        return foodsWritten.get();
    }

    /**
     * Get total number of foods that failed to write.
     */
    public int getFoodsFailed() {
        return foodsFailed.get();
    }

    /**
     * Reset statistics.
     */
    public void resetStatistics() {
        foodsWritten.set(0);
        foodsFailed.set(0);
    }
}
