package com.healthapp.adapter.outbound.persistence;

import com.healthapp.adapter.outbound.persistence.entity.PhytochemicalEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for PhytochemicalEntity.
 * This is an ADAPTER layer component.
 * Story 1.4: USDA FoodData Central Source Adapter
 */
@Repository
public interface SpringDataPhytochemicalRepository extends JpaRepository<PhytochemicalEntity, Long> {

    /**
     * Find a phytochemical by its code.
     * @param code the phytochemical code
     * @return the phytochemical entity if found
     */
    Optional<PhytochemicalEntity> findByCode(String code);

    /**
     * Find a phytochemical by its name.
     * @param name the phytochemical name
     * @return the phytochemical entity if found
     */
    Optional<PhytochemicalEntity> findByName(String name);
}
