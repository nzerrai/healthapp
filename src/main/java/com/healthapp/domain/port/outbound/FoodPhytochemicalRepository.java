package com.healthapp.domain.port.outbound;

import com.healthapp.domain.model.FoodPhytochemical;

import java.util.List;
import java.util.Optional;

/**
 * Port (interface) for FoodPhytochemical repository operations.
 * Pure domain interface - NO framework dependencies.
 * Story 1.4: USDA FoodData Central Source Adapter
 *
 * Implementation will be in adapter layer (JpaFoodPhytochemicalRepositoryAdapter).
 */
public interface FoodPhytochemicalRepository {

    /**
     * Save a food phytochemical (create or update).
     * @param foodPhytochemical the food phytochemical to save
     * @return the saved food phytochemical with ID populated
     */
    FoodPhytochemical save(FoodPhytochemical foodPhytochemical);

    /**
     * Save multiple food phytochemicals.
     * @param foodPhytochemicals list of food phytochemicals to save
     * @return list of saved food phytochemicals with IDs populated
     */
    List<FoodPhytochemical> saveAll(List<FoodPhytochemical> foodPhytochemicals);

    /**
     * Find a food phytochemical by its ID.
     * @param id the food phytochemical ID
     * @return the food phytochemical if found
     */
    Optional<FoodPhytochemical> findById(Long id);

    /**
     * Find all food phytochemicals for a specific food ID.
     * @param foodId the food ID
     * @return list of food phytochemicals for this food
     */
    List<FoodPhytochemical> findByFoodId(Long foodId);

    /**
     * Find all food phytochemicals.
     * @return list of all food phytochemicals
     */
    List<FoodPhytochemical> findAll();

    /**
     * Delete a food phytochemical by ID.
     * @param id the food phytochemical ID
     */
    void deleteById(Long id);

    /**
     * Delete all food phytochemicals for a specific food ID.
     * @param foodId the food ID
     */
    void deleteByFoodId(Long foodId);
}
