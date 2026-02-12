package com.healthapp.adapter.inbound.rest;

import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.domain.model.ExtractionStatus;
import com.healthapp.domain.port.outbound.ExtractionJobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit test for JobStatusController.
 * Tests job status query endpoint without Spring context.
 */
class JobStatusControllerTest {

    private JobExplorer jobExplorer;
    private ExtractionJobRepository extractionJobRepository;
    private JobStatusController controller;

    @BeforeEach
    void setUp() {
        jobExplorer = mock(JobExplorer.class);
        extractionJobRepository = mock(ExtractionJobRepository.class);
        controller = new JobStatusController(jobExplorer, extractionJobRepository);
    }

    @Test
    void shouldReturnJobStatus() {
        // Given
        Long jobId = 1L;
        Long extractionJobId = 100L;

        JobInstance jobInstance = new JobInstance(1L, "sampleJob");
        JobExecution jobExecution = new JobExecution(jobInstance, jobId, new JobParameters());
        jobExecution.setStatus(BatchStatus.COMPLETED);
        jobExecution.setStartTime(LocalDateTime.now().minusSeconds(10));
        jobExecution.setEndTime(LocalDateTime.now());

        ExecutionContext executionContext = new ExecutionContext();
        executionContext.putLong("extractionJobId", extractionJobId);
        jobExecution.setExecutionContext(executionContext);

        ExtractionJob extractionJob = new ExtractionJob();
        extractionJob.setId(extractionJobId);
        extractionJob.setSource("USDA");
        extractionJob.setStatus(ExtractionStatus.COMPLETED);
        extractionJob.setStartTime(LocalDateTime.now().minusSeconds(10));
        extractionJob.setEndTime(LocalDateTime.now());
        extractionJob.setRecordsProcessed(42);
        extractionJob.setExecutionTimeMs(10000L);

        when(jobExplorer.getJobExecution(jobId)).thenReturn(jobExecution);
        when(extractionJobRepository.findById(extractionJobId))
            .thenReturn(Optional.of(extractionJob));

        // When
        ResponseEntity<?> response = controller.getJobStatus(jobId);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturn404WhenJobNotFound() {
        // Given
        Long jobId = 999L;
        when(jobExplorer.getJobExecution(jobId)).thenReturn(null);

        // When
        ResponseEntity<?> response = controller.getJobStatus(jobId);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void shouldHandleMissingExtractionJob() {
        // Given
        Long jobId = 1L;

        JobInstance jobInstance = new JobInstance(1L, "sampleJob");
        JobExecution jobExecution = new JobExecution(jobInstance, jobId, new JobParameters());
        jobExecution.setStatus(BatchStatus.COMPLETED);
        jobExecution.setStartTime(LocalDateTime.now().minusSeconds(10));
        jobExecution.setExecutionContext(new ExecutionContext());

        when(jobExplorer.getJobExecution(jobId)).thenReturn(jobExecution);

        // When - extractionJobId defaults to -1 (not set in context)
        ResponseEntity<?> response = controller.getJobStatus(jobId);

        // Then - should return 200 with basic info (no metrics)
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }
}
