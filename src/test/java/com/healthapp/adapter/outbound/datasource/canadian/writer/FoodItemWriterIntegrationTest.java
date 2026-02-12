package com.healthapp.adapter.outbound.datasource.canadian.writer;

import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.FoodRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.item.Chunk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Integration tests for FoodItemWriter.
 * Story 1.5: CNF & CoFID Adapters - AC#2
 */
class FoodItemWriterIntegrationTest {

    private FoodItemWriter writer;
    private FoodRepository foodRepository;

    @BeforeEach
    void setUp() {
        foodRepository = mock(FoodRepository.class);
        writer = new FoodItemWriter(foodRepository);
    }

    @Test
    void shouldWriteSingleFoodSuccessfully() {
        // When: Writing a single food
        Food food = new Food();
        food.setName("Apple");
        food.setSource("CNF");
        Chunk<Food> chunk = new Chunk<>(java.util.List.of(food));

        when(foodRepository.save(any(Food.class))).thenReturn(food);
        writer.write(chunk);

        // Then: Should persist food
        verify(foodRepository, times(1)).save(any(Food.class));
        assertThat(writer.getFoodsWritten()).isEqualTo(1);
        assertThat(writer.getFoodsFailed()).isEqualTo(0);
    }

    @Test
    void shouldWriteMultipleFoodsSuccessfully() {
        // When: Writing multiple foods
        Food food1 = new Food();
        food1.setName("Apple");

        Food food2 = new Food();
        food2.setName("Chicken");

        Chunk<Food> chunk = new Chunk<>(java.util.List.of(food1, food2));

        when(foodRepository.save(any(Food.class)))
            .thenReturn(food1)
            .thenReturn(food2);

        writer.write(chunk);

        // Then: Should persist all foods
        verify(foodRepository, times(2)).save(any(Food.class));
        assertThat(writer.getFoodsWritten()).isEqualTo(2);
    }

    @Test
    void shouldHandleWriteFailureGracefully() {
        // When: Repository throws exception for second food but succeeds for first
        Food food1 = new Food();
        food1.setName("Apple");

        Food food2 = new Food();
        food2.setName("Chicken");

        Chunk<Food> chunk = new Chunk<>(java.util.List.of(food1, food2));

        // Mock to return success for first, fail for second
        when(foodRepository.save(any(Food.class)))
            .thenReturn(food1)
            .thenThrow(new RuntimeException("Database error"));

        writer.write(chunk);

        // Then: Should continue writing after error
        verify(foodRepository, times(2)).save(any(Food.class));
        assertThat(writer.getFoodsWritten()).isEqualTo(1);
        assertThat(writer.getFoodsFailed()).isEqualTo(1);
    }

    @Test
    void shouldTrackStatisticsAccurately() {
        // When: Writing multiple batches of foods
        Food food1 = new Food();
        food1.setName("Apple");

        Chunk<Food> chunk1 = new Chunk<>(java.util.List.of(food1));
        when(foodRepository.save(any(Food.class))).thenReturn(food1);

        writer.write(chunk1);
        assertThat(writer.getFoodsWritten()).isEqualTo(1);

        Food food2 = new Food();
        food2.setName("Chicken");
        Chunk<Food> chunk2 = new Chunk<>(java.util.List.of(food2));

        writer.write(chunk2);

        // Then: Should track cumulative statistics
        assertThat(writer.getFoodsWritten()).isEqualTo(2);
    }

    @Test
    void shouldResetStatisticsOnDemand() {
        // When: Writing foods and then resetting stats
        Food food = new Food();
        food.setName("Apple");
        Chunk<Food> chunk = new Chunk<>(java.util.List.of(food));

        when(foodRepository.save(any(Food.class))).thenReturn(food);
        writer.write(chunk);
        assertThat(writer.getFoodsWritten()).isEqualTo(1);

        // Reset statistics
        writer.resetStatistics();

        // Then: Statistics should be reset
        assertThat(writer.getFoodsWritten()).isEqualTo(0);
        assertThat(writer.getFoodsFailed()).isEqualTo(0);
    }
}
