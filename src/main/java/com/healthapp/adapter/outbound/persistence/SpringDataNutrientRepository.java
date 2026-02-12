package com.healthapp.adapter.outbound.persistence;

import com.healthapp.adapter.outbound.persistence.entity.NutrientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for NutrientEntity.
 * This is an ADAPTER layer component.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 */
@Repository
public interface SpringDataNutrientRepository extends JpaRepository<NutrientEntity, Long> {

    /**
     * Find a nutrient by its name.
     * @param name the nutrient name
     * @return the nutrient entity if found
     */
    Optional<NutrientEntity> findByName(String name);

    /**
     * Find a nutrient by its INFOODS code.
     * @param infoodsCode the INFOODS standard code
     * @return the nutrient entity if found
     */
    Optional<NutrientEntity> findByInfoodsCode(String infoodsCode);
}
