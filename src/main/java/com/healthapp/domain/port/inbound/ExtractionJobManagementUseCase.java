package com.healthapp.domain.port.inbound;

import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.domain.model.ExtractionStatus;

import java.util.List;
import java.util.Optional;

/**
 * Inbound port (use case) for ExtractionJob management
 * This is a domain interface - NO Spring dependencies
 * Domain services will implement this interface
 */
public interface ExtractionJobManagementUseCase {

    /**
     * Create a new ExtractionJob entity
     */
    ExtractionJob createJob(ExtractionJob job);

    /**
     * Update an existing ExtractionJob entity
     */
    ExtractionJob updateJob(ExtractionJob job);

    /**
     * Get an ExtractionJob by its ID
     */
    Optional<ExtractionJob> getJobById(Long id);

    /**
     * Get all ExtractionJob entities
     */
    List<ExtractionJob> getAllJobs();

    /**
     * Get ExtractionJob entities by source with pagination
     * @param source the data source
     * @param page page number (0-indexed)
     * @param size page size
     * @return list of jobs for the requested page
     */
    List<ExtractionJob> getJobsBySource(String source, int page, int size);

    /**
     * Get ExtractionJob entities by status with pagination
     * @param status the job status
     * @param page page number (0-indexed)
     * @param size page size
     * @return list of jobs for the requested page
     */
    List<ExtractionJob> getJobsByStatus(ExtractionStatus status, int page, int size);
}
