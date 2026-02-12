package com.healthapp.adapter.outbound.persistence;

import com.healthapp.adapter.outbound.persistence.entity.ExtractionJobEntity;
import com.healthapp.domain.model.ExtractionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data JPA repository for ExtractionJobEntity - Infrastructure layer
 * This is internal to the adapter and should NOT be exposed to the domain
 */
interface SpringDataExtractionJobRepository extends JpaRepository<ExtractionJobEntity, Long> {

    Page<ExtractionJobEntity> findBySource(String source, Pageable pageable);

    Page<ExtractionJobEntity> findByStatus(ExtractionStatus status, Pageable pageable);
}
