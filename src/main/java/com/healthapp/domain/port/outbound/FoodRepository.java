package com.healthapp.domain.port.outbound;

import com.healthapp.domain.model.Food;

import java.util.List;
import java.util.Optional;

/**
 * Outbound port for Food persistence
 * This is a domain interface - NO Spring/JPA dependencies
 * Adapters in the infrastructure layer will implement this interface
 */
public interface FoodRepository {

    /**
     * Save a Food entity (create or update)
     */
    Food save(Food food);

    /**
     * Find a Food by its ID
     */
    Optional<Food> findById(Long id);

    /**
     * Find all Food entities
     */
    List<Food> findAll();

    /**
     * Find Food entities by source
     */
    List<Food> findBySource(String source);

    /**
     * Find Food entities by source with pagination
     * @param source the data source
     * @param page page number (0-indexed)
     * @param size page size
     * @return list of foods for the requested page
     */
    List<Food> findBySource(String source, int page, int size);

    /**
     * Delete a Food by its ID
     */
    void deleteById(Long id);

    /**
     * Count all Food entities
     */
    long count();
}
