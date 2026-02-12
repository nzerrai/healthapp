package com.healthapp.adapter.inbound.rest.dto;

import java.time.LocalDateTime;

/**
 * DTO for job status query response.
 * Returned when querying job status via REST API.
 */
public record JobStatusResponse(
    Long jobId,
    String jobName,
    String status,
    LocalDateTime startTime,
    LocalDateTime endTime,
    Integer recordsProcessed,
    Long executionTimeMs
) {
}
