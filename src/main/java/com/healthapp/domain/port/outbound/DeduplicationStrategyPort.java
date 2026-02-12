package com.healthapp.domain.port.outbound;

import com.healthapp.domain.model.Food;

/**
 * Port for deduplication strategy operations
 */
public interface DeduplicationStrategyPort {
    Food selectCanonicalFood(Food food1, Food food2);
}
