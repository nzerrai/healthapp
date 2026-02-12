package com.healthapp.domain.port.inbound;

/**
 * Domain use case for data ingestion orchestration.
 * Pure Java interface - NO Spring or Spring Batch dependencies.
 *
 * Hexagonal architecture: Inbound port (use case interface)
 * Implemented by: adapter layer (batch adapter service)
 */
public interface DataIngestionUseCase {

    /**
     * Trigger data ingestion from a specific source.
     *
     * @param source Data source name (USDA, CIQUAL, etc.)
     * @return Ingestion result with job ID and status
     */
    IngestionResult triggerIngestion(String source);

    /**
     * Get status of a data ingestion job.
     *
     * @param jobId Spring Batch job execution ID
     * @return Ingestion status with metrics
     */
    IngestionStatus getIngestionStatus(Long jobId);

    /**
     * Result of triggering an ingestion job.
     */
    record IngestionResult(
        Long jobId,
        String jobName,
        String status
    ) {
    }

    /**
     * Status of an ingestion job.
     */
    record IngestionStatus(
        Long jobId,
        String jobName,
        String status,
        Integer recordsProcessed,
        Long executionTimeMs
    ) {
    }
}
