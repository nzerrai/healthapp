package com.healthapp.adapter.inbound.rest.mapper;

import com.healthapp.adapter.inbound.rest.dto.JobExecutionResponse;
import com.healthapp.adapter.inbound.rest.dto.JobStatusResponse;
import com.healthapp.domain.model.ExtractionJob;
import org.springframework.batch.core.JobExecution;

import java.time.Duration;

/**
 * Mapper for converting between Spring Batch JobExecution and REST DTOs.
 * Follows hexagonal architecture: adapter layer converts framework objects to DTOs.
 */
public class JobResponseMapper {

    /**
     * Convert Spring Batch JobExecution to JobExecutionResponse DTO.
     */
    public static JobExecutionResponse toExecutionResponse(JobExecution jobExecution) {
        if (jobExecution == null) {
            return null;
        }

        return new JobExecutionResponse(
            jobExecution.getId(),
            jobExecution.getJobInstance().getJobName(),
            jobExecution.getStartTime(),  // Already LocalDateTime in Spring Batch 5
            jobExecution.getStatus().name()
        );
    }

    /**
     * Convert domain ExtractionJob to JobStatusResponse DTO.
     */
    public static JobStatusResponse toStatusResponse(
        ExtractionJob extractionJob,
        Long springBatchJobId,
        String jobName
    ) {
        if (extractionJob == null) {
            return null;
        }

        // Use executionTimeMs from domain model if available
        Long executionTimeMs = extractionJob.getExecutionTimeMs();

        // If not set, calculate from timestamps
        if (executionTimeMs == null &&
            extractionJob.getStartTime() != null &&
            extractionJob.getEndTime() != null) {
            executionTimeMs = Duration.between(
                extractionJob.getStartTime(),
                extractionJob.getEndTime()
            ).toMillis();
        }

        return new JobStatusResponse(
            springBatchJobId,
            jobName,
            extractionJob.getStatus().name(),
            extractionJob.getStartTime(),
            extractionJob.getEndTime(),
            extractionJob.getRecordsProcessed(),
            executionTimeMs
        );
    }
}
