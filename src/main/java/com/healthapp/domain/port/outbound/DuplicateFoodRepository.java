package com.healthapp.domain.port.outbound;

import com.healthapp.domain.model.DuplicateFood;

import java.util.List;
import java.util.Optional;

/**
 * Outbound port for DuplicateFood persistence.
 * Tracks duplicate food records across sources (CNF, CoFID, etc.)
 * Story 1.5: CNF & CoFID Adapters - AC#2
 */
public interface DuplicateFoodRepository {

    /**
     * Save a DuplicateFood record (create or update)
     */
    DuplicateFood save(DuplicateFood duplicateFood);

    /**
     * Find all duplicate pairs for a specific food ID
     */
    List<DuplicateFood> findByFoodId(Long foodId);

    /**
     * Find duplicate by both food IDs (order-independent)
     */
    Optional<DuplicateFood> findByFoodIds(Long foodId1, Long foodId2);

    /**
     * Find all unresolved duplicates (resolvedFoodId is null)
     */
    List<DuplicateFood> findUnresolved();

    /**
     * Count total duplicate pairs
     */
    long count();

    /**
     * Delete a duplicate record
     */
    void deleteById(Long id);
}
