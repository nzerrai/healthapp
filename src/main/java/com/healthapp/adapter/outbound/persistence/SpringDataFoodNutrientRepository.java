package com.healthapp.adapter.outbound.persistence;

import com.healthapp.adapter.outbound.persistence.entity.FoodNutrientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for FoodNutrientEntity.
 * This is an ADAPTER layer component.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 */
@Repository
public interface SpringDataFoodNutrientRepository extends JpaRepository<FoodNutrientEntity, Long> {

    /**
     * Find all food nutrients for a specific food ID.
     * @param foodId the food ID
     * @return list of food nutrient entities
     */
    List<FoodNutrientEntity> findByFoodId(Long foodId);

    /**
     * Delete all food nutrients for a specific food ID.
     * @param foodId the food ID
     */
    void deleteByFoodId(Long foodId);
}
