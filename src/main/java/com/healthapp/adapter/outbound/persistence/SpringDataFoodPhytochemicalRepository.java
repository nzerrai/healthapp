package com.healthapp.adapter.outbound.persistence;

import com.healthapp.adapter.outbound.persistence.entity.FoodPhytochemicalEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for FoodPhytochemicalEntity.
 * This is an ADAPTER layer component.
 * Story 1.4: USDA FoodData Central Source Adapter
 */
@Repository
public interface SpringDataFoodPhytochemicalRepository extends JpaRepository<FoodPhytochemicalEntity, Long> {

    /**
     * Find all phytochemicals for a specific food ID.
     * @param foodId the food ID
     * @return list of food phytochemical entities
     */
    @Query("SELECT fp FROM FoodPhytochemicalEntity fp WHERE fp.food.id = :foodId")
    List<FoodPhytochemicalEntity> findByFoodId(@Param("foodId") Long foodId);

    /**
     * Delete all phytochemicals for a specific food ID.
     * @param foodId the food ID
     */
    @Query("DELETE FROM FoodPhytochemicalEntity fp WHERE fp.food.id = :foodId")
    void deleteByFoodId(@Param("foodId") Long foodId);
}
