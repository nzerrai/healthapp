package com.healthapp.domain.port.inbound;

import com.healthapp.domain.model.Food;

import java.util.List;
import java.util.Optional;

/**
 * Inbound port (use case) for Food management
 * This is a domain interface - NO Spring dependencies
 * Domain services will implement this interface
 */
public interface FoodManagementUseCase {

    /**
     * Create a new Food entity
     */
    Food createFood(Food food);

    /**
     * Update an existing Food entity
     */
    Food updateFood(Food food);

    /**
     * Delete a Food by its ID
     */
    void deleteFood(Long id);

    /**
     * Get a Food by its ID
     */
    Optional<Food> getFoodById(Long id);

    /**
     * Get all Food entities
     */
    List<Food> getAllFoods();

    /**
     * Get Food entities by source with pagination
     * @param source the data source
     * @param page page number (0-indexed)
     * @param size page size
     * @return list of foods for the requested page
     */
    List<Food> getFoodsBySource(String source, int page, int size);
}
