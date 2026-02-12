package com.healthapp.domain.port.outbound;

import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.domain.model.ExtractionStatus;

import java.util.List;
import java.util.Optional;

/**
 * Outbound port for ExtractionJob persistence
 * This is a domain interface - NO Spring/JPA dependencies
 * Adapters in the infrastructure layer will implement this interface
 */
public interface ExtractionJobRepository {

    /**
     * Save an ExtractionJob entity (create or update)
     */
    ExtractionJob save(ExtractionJob job);

    /**
     * Find an ExtractionJob by its ID
     */
    Optional<ExtractionJob> findById(Long id);

    /**
     * Find all ExtractionJob entities
     */
    List<ExtractionJob> findAll();

    /**
     * Find ExtractionJob entities by source
     */
    List<ExtractionJob> findBySource(String source);

    /**
     * Find ExtractionJob entities by source with pagination
     * @param source the data source
     * @param page page number (0-indexed)
     * @param size page size
     * @return list of jobs for the requested page
     */
    List<ExtractionJob> findBySource(String source, int page, int size);

    /**
     * Find ExtractionJob entities by status
     */
    List<ExtractionJob> findByStatus(ExtractionStatus status);

    /**
     * Find ExtractionJob entities by status with pagination
     * @param status the job status
     * @param page page number (0-indexed)
     * @param size page size
     * @return list of jobs for the requested page
     */
    List<ExtractionJob> findByStatus(ExtractionStatus status, int page, int size);

    /**
     * Delete an ExtractionJob by its ID
     */
    void deleteById(Long id);

    /**
     * Count all ExtractionJob entities
     */
    long count();
}
