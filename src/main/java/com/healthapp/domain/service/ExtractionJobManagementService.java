package com.healthapp.domain.service;

import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.domain.model.ExtractionStatus;
import com.healthapp.domain.port.inbound.ExtractionJobManagementUseCase;
import com.healthapp.domain.port.outbound.ExtractionJobRepository;

import java.util.List;
import java.util.Optional;

/**
 * Domain service implementing ExtractionJobManagementUseCase
 * NO Spring annotations - this is pure domain logic
 * Business rules and validations are implemented here
 */
public class ExtractionJobManagementService implements ExtractionJobManagementUseCase {

    private final ExtractionJobRepository extractionJobRepository;

    // Pure constructor injection (no @Autowired)
    public ExtractionJobManagementService(ExtractionJobRepository extractionJobRepository) {
        this.extractionJobRepository = extractionJobRepository;
    }

    @Override
    public ExtractionJob createJob(ExtractionJob job) {
        validateJob(job);
        return extractionJobRepository.save(job);
    }

    @Override
    public ExtractionJob updateJob(ExtractionJob job) {
        validateJob(job);
        if (job.getId() == null) {
            throw new IllegalArgumentException("ExtractionJob ID is required for update");
        }
        return extractionJobRepository.save(job);
    }

    @Override
    public Optional<ExtractionJob> getJobById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ExtractionJob ID cannot be null");
        }
        return extractionJobRepository.findById(id);
    }

    @Override
    public List<ExtractionJob> getAllJobs() {
        return extractionJobRepository.findAll();
    }

    @Override
    public List<ExtractionJob> getJobsBySource(String source, int page, int size) {
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("Source is required");
        }
        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("Page size must be positive");
        }
        return extractionJobRepository.findBySource(source, page, size);
    }

    @Override
    public List<ExtractionJob> getJobsByStatus(ExtractionStatus status, int page, int size) {
        if (status == null) {
            throw new IllegalArgumentException("Status is required");
        }
        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("Page size must be positive");
        }
        return extractionJobRepository.findByStatus(status, page, size);
    }

    /**
     * Domain validation logic for ExtractionJob entity
     */
    private void validateJob(ExtractionJob job) {
        if (job == null) {
            throw new IllegalArgumentException("ExtractionJob cannot be null");
        }
        if (job.getSource() == null || job.getSource().isBlank()) {
            throw new IllegalArgumentException("ExtractionJob source is required");
        }
        if (!isValidSource(job.getSource())) {
            throw new IllegalArgumentException(
                "Invalid source. Must be one of: USDA, CIQUAL, CNF, COFID, PFAF, DUKE"
            );
        }
        if (job.getStatus() == null) {
            throw new IllegalArgumentException("ExtractionJob status is required");
        }
        if (job.getStartTime() == null) {
            throw new IllegalArgumentException("ExtractionJob start time is required");
        }
        if (job.getVersion() != null && job.getVersion().length() > 20) {
            throw new IllegalArgumentException("Version must not exceed 20 characters");
        }
    }

    /**
     * Domain rule: valid data sources
     */
    private boolean isValidSource(String source) {
        return List.of("USDA", "CIQUAL", "CNF", "COFID", "PFAF", "DUKE").contains(source);
    }
}
