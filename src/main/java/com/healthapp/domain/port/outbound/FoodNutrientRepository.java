package com.healthapp.domain.port.outbound;

import com.healthapp.domain.model.FoodNutrient;

import java.util.List;
import java.util.Optional;

/**
 * Port (interface) for FoodNutrient repository operations.
 * Pure domain interface - NO framework dependencies.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 *
 * Implementation will be in adapter layer (JpaFoodNutrientRepositoryAdapter).
 */
public interface FoodNutrientRepository {

    /**
     * Save a food nutrient (create or update).
     * @param foodNutrient the food nutrient to save
     * @return the saved food nutrient with ID populated
     */
    FoodNutrient save(FoodNutrient foodNutrient);

    /**
     * Save multiple food nutrients.
     * @param foodNutrients list of food nutrients to save
     * @return list of saved food nutrients with IDs populated
     */
    List<FoodNutrient> saveAll(List<FoodNutrient> foodNutrients);

    /**
     * Find a food nutrient by its ID.
     * @param id the food nutrient ID
     * @return the food nutrient if found
     */
    Optional<FoodNutrient> findById(Long id);

    /**
     * Find all food nutrients for a specific food ID.
     * @param foodId the food ID
     * @return list of food nutrients for this food
     */
    List<FoodNutrient> findByFoodId(Long foodId);

    /**
     * Find all food nutrients.
     * @return list of all food nutrients
     */
    List<FoodNutrient> findAll();

    /**
     * Delete a food nutrient by ID.
     * @param id the food nutrient ID
     */
    void deleteById(Long id);

    /**
     * Delete all food nutrients for a specific food ID.
     * @param foodId the food ID
     */
    void deleteByFoodId(Long foodId);
}
