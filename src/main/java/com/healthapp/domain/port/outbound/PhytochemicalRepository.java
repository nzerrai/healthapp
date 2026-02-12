package com.healthapp.domain.port.outbound;

import com.healthapp.domain.model.Phytochemical;

import java.util.List;
import java.util.Optional;

/**
 * Port (interface) for Phytochemical repository operations.
 * Pure domain interface - NO framework dependencies.
 * Story 1.4: USDA FoodData Central Source Adapter
 *
 * Implementation will be in adapter layer (JpaPhytochemicalRepositoryAdapter).
 */
public interface PhytochemicalRepository {

    /**
     * Save a phytochemical (create or update).
     * @param phytochemical the phytochemical to save
     * @return the saved phytochemical with ID populated
     */
    Phytochemical save(Phytochemical phytochemical);

    /**
     * Find a phytochemical by its ID.
     * @param id the phytochemical ID
     * @return the phytochemical if found
     */
    Optional<Phytochemical> findById(Long id);

    /**
     * Find a phytochemical by its code (e.g., "QUER", "BCAR").
     * @param code the phytochemical code
     * @return the phytochemical if found
     */
    Optional<Phytochemical> findByCode(String code);

    /**
     * Find a phytochemical by its name (e.g., "Quercetin", "Beta-carotene").
     * @param name the phytochemical name
     * @return the phytochemical if found
     */
    Optional<Phytochemical> findByName(String name);

    /**
     * Find all phytochemicals.
     * @return list of all phytochemicals
     */
    List<Phytochemical> findAll();

    /**
     * Delete a phytochemical by ID.
     * @param id the phytochemical ID
     */
    void deleteById(Long id);
}
