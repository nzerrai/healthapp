package com.healthapp.domain.port.outbound;

import com.healthapp.domain.model.Nutrient;

import java.util.List;
import java.util.Optional;

/**
 * Port (interface) for Nutrient repository operations.
 * Pure domain interface - NO framework dependencies.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 *
 * Implementation will be in adapter layer (JpaNutrientRepositoryAdapter).
 */
public interface NutrientRepository {

    /**
     * Save a nutrient (create or update).
     * @param nutrient the nutrient to save
     * @return the saved nutrient with ID populated
     */
    Nutrient save(Nutrient nutrient);

    /**
     * Find a nutrient by its ID.
     * @param id the nutrient ID
     * @return the nutrient if found
     */
    Optional<Nutrient> findById(Long id);

    /**
     * Find a nutrient by its name (e.g., "Protéines").
     * @param name the nutrient name
     * @return the nutrient if found
     */
    Optional<Nutrient> findByName(String name);

    /**
     * Find a nutrient by its INFOODS code (e.g., "PROT", "VITC").
     * @param infoodsCode the INFOODS standard code
     * @return the nutrient if found
     */
    Optional<Nutrient> findByInfoodsCode(String infoodsCode);

    /**
     * Find all nutrients.
     * @return list of all nutrients
     */
    List<Nutrient> findAll();

    /**
     * Delete a nutrient by ID.
     * @param id the nutrient ID
     */
    void deleteById(Long id);
}
