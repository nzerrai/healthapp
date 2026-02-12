package com.healthapp.adapter.inbound.batch.listener;

import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.domain.model.ExtractionStatus;
import com.healthapp.domain.port.outbound.ExtractionJobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.*;
import org.springframework.batch.item.ExecutionContext;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for JobExecutionTrackerListener.
 * Tests lifecycle tracking in extraction_jobs table.
 */
class JobExecutionTrackerListenerTest {

    private ExtractionJobRepository extractionJobRepository;
    private JobExecutionTrackerListener listener;
    private JobExecution jobExecution;

    @BeforeEach
    void setUp() {
        extractionJobRepository = mock(ExtractionJobRepository.class);
        listener = new JobExecutionTrackerListener(extractionJobRepository);

        // Create mock job execution
        JobParameters jobParameters = new JobParametersBuilder()
            .addString("source", "USDA")
            .addLong("time", System.currentTimeMillis())
            .toJobParameters();

        JobInstance jobInstance = new JobInstance(1L, "sampleJob");
        jobExecution = new JobExecution(jobInstance, 1L, jobParameters);
        jobExecution.setExecutionContext(new ExecutionContext());
    }

    @Test
    void shouldLogStartTime() {
        // Given
        ExtractionJob savedJob = new ExtractionJob();
        savedJob.setId(100L);
        savedJob.setSource("USDA");
        savedJob.setStatus(ExtractionStatus.IN_PROGRESS);
        savedJob.setStartTime(LocalDateTime.now());

        when(extractionJobRepository.save(any(ExtractionJob.class)))
            .thenReturn(savedJob);

        // When
        listener.beforeJob(jobExecution);

        // Then
        verify(extractionJobRepository).save(argThat(job ->
            job.getSource().equals("USDA") &&
            job.getStatus() == ExtractionStatus.IN_PROGRESS &&
            job.getStartTime() != null &&
            job.getRecordsProcessed() == 0
        ));

        // Verify extractionJobId stored in execution context
        Long extractionJobId = jobExecution.getExecutionContext()
            .getLong("extractionJobId");
        assertThat(extractionJobId).isEqualTo(100L);
    }

    @Test
    void shouldLogEndTime() {
        // Given
        ExtractionJob existingJob = new ExtractionJob();
        existingJob.setId(100L);
        existingJob.setSource("USDA");
        existingJob.setStatus(ExtractionStatus.IN_PROGRESS);
        existingJob.setStartTime(LocalDateTime.now().minusSeconds(5));
        existingJob.setRecordsProcessed(0);

        jobExecution.getExecutionContext().putLong("extractionJobId", 100L);
        jobExecution.setStatus(BatchStatus.COMPLETED);

        when(extractionJobRepository.findById(100L))
            .thenReturn(Optional.of(existingJob));
        when(extractionJobRepository.save(any(ExtractionJob.class)))
            .thenReturn(existingJob);

        // When
        listener.afterJob(jobExecution);

        // Then
        verify(extractionJobRepository).save(argThat(job ->
            job.getId() == 100L &&
            job.getStatus() == ExtractionStatus.COMPLETED &&
            job.getEndTime() != null &&
            job.getExecutionTimeMs() != null &&
            job.getExecutionTimeMs() > 0
        ));
    }

    @Test
    void shouldCalculateRecordsProcessed() {
        // Given
        ExtractionJob existingJob = new ExtractionJob();
        existingJob.setId(100L);
        existingJob.setSource("USDA");
        existingJob.setStatus(ExtractionStatus.IN_PROGRESS);
        existingJob.setStartTime(LocalDateTime.now().minusSeconds(10));
        existingJob.setRecordsProcessed(0);

        jobExecution.getExecutionContext().putLong("extractionJobId", 100L);
        jobExecution.setStatus(BatchStatus.COMPLETED);

        // Create mock step execution with write count
        StepExecution stepExecution = new StepExecution("sampleStep", jobExecution);
        stepExecution.setWriteCount(42);
        jobExecution.addStepExecutions(Collections.singletonList(stepExecution));

        when(extractionJobRepository.findById(100L))
            .thenReturn(Optional.of(existingJob));
        when(extractionJobRepository.save(any(ExtractionJob.class)))
            .thenReturn(existingJob);

        // When
        listener.afterJob(jobExecution);

        // Then
        verify(extractionJobRepository).save(argThat(job ->
            job.getId() == 100L &&
            job.getRecordsProcessed() == 42
        ));
    }

    @Test
    void shouldLogErrorOnFailure() {
        // Given
        ExtractionJob existingJob = new ExtractionJob();
        existingJob.setId(100L);
        existingJob.setSource("USDA");
        existingJob.setStatus(ExtractionStatus.IN_PROGRESS);
        existingJob.setStartTime(LocalDateTime.now().minusSeconds(5));
        existingJob.setRecordsProcessed(0);

        jobExecution.getExecutionContext().putLong("extractionJobId", 100L);
        jobExecution.setStatus(BatchStatus.FAILED);
        jobExecution.addFailureException(new RuntimeException("Database connection failed"));

        when(extractionJobRepository.findById(100L))
            .thenReturn(Optional.of(existingJob));
        when(extractionJobRepository.save(any(ExtractionJob.class)))
            .thenReturn(existingJob);

        // When
        listener.afterJob(jobExecution);

        // Then
        verify(extractionJobRepository).save(argThat(job ->
            job.getId() == 100L &&
            job.getStatus() == ExtractionStatus.FAILED &&
            job.getErrorLog() != null &&
            job.getErrorLog().contains("RuntimeException") &&
            job.getErrorLog().contains("Database connection failed")
        ));
    }
}
