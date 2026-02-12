package com.healthapp.adapter.outbound.persistence;

import com.healthapp.adapter.outbound.persistence.entity.FoodEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for FoodEntity - Infrastructure layer
 * This is internal to the adapter and should NOT be exposed to the domain
 */
interface SpringDataFoodRepository extends JpaRepository<FoodEntity, Long> {

    Page<FoodEntity> findBySource(String source, Pageable pageable);

    long countBySource(String source);
}
