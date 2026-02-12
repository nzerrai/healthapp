package com.healthapp.adapter.inbound.rest.dto;

import java.time.LocalDateTime;

/**
 * DTO for job execution response.
 * Returned when triggering a job via REST API.
 */
public record JobExecutionResponse(
    Long jobId,
    String jobName,
    LocalDateTime startTime,
    String status
) {
}
