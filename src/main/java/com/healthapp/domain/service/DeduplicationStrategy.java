package com.healthapp.domain.service;

import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.DeduplicationStrategyPort;

/**
 * Strategy interface for determining which food record to keep when duplicates are found.
 * Story 1.5: CNF & CoFID Adapters - AC#2
 */
public interface DeduplicationStrategy extends DeduplicationStrategyPort {

    /**
     * Determine which food should be kept as the canonical record.
     * @param food1 First food (typically from CNF)
     * @param food2 Second food (typically from CoFID)
     * @return The food to keep, with merged nutrient data
     */
    Food selectCanonicalFood(Food food1, Food food2);

    /**
     * Get the preference order for sources.
     * @return Array of source names in preference order
     */
    String[] getSourcePreferenceOrder();
}
