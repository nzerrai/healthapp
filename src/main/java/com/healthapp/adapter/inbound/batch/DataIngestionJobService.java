package com.healthapp.adapter.inbound.batch;

import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.domain.port.inbound.DataIngestionUseCase;
import com.healthapp.domain.port.outbound.ExtractionJobRepository;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;

/**
 * Implementation of DataIngestionUseCase using Spring Batch.
 * Hexagonal architecture: Adapter implementation of domain use case.
 *
 * This service bridges the domain layer (use case) with Spring Batch framework.
 */
@Service
public class DataIngestionJobService implements DataIngestionUseCase {

    private final JobLauncher jobLauncher;
    private final JobExplorer jobExplorer;
    private final ExtractionJobRepository extractionJobRepository;
    private final Map<String, Job> jobs;

    public DataIngestionJobService(
        JobLauncher jobLauncher,
        JobExplorer jobExplorer,
        ExtractionJobRepository extractionJobRepository,
        Map<String, Job> jobs
    ) {
        this.jobLauncher = jobLauncher;
        this.jobExplorer = jobExplorer;
        this.extractionJobRepository = extractionJobRepository;
        this.jobs = jobs;
    }

    @Override
    public IngestionResult triggerIngestion(String source) {
        // For now, use sample job - future stories will add source-specific jobs
        Job job = jobs.get("sampleJob");

        if (job == null) {
            throw new IllegalArgumentException("Job not found: sampleJob");
        }

        // Create unique job parameters
        JobParameters parameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .addString("source", source)
            .toJobParameters();

        try {
            JobExecution execution = jobLauncher.run(job, parameters);

            return new IngestionResult(
                execution.getId(),
                execution.getJobInstance().getJobName(),
                execution.getStatus().name()
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to trigger ingestion job", e);
        }
    }

    @Override
    public IngestionStatus getIngestionStatus(Long jobId) {
        // Get Spring Batch job execution
        JobExecution jobExecution = jobExplorer.getJobExecution(jobId);

        if (jobExecution == null) {
            throw new IllegalArgumentException("Job execution not found: " + jobId);
        }

        // Get extraction job ID from execution context
        Long extractionJobId = jobExecution.getExecutionContext()
            .getLong("extractionJobId", -1L);

        Integer recordsProcessed = null;
        Long executionTimeMs = null;

        if (extractionJobId != -1L) {
            // Get detailed metrics from extraction_jobs table
            ExtractionJob extractionJob = extractionJobRepository.findById(extractionJobId)
                .orElse(null);

            if (extractionJob != null) {
                recordsProcessed = extractionJob.getRecordsProcessed();

                if (extractionJob.getStartTime() != null && extractionJob.getEndTime() != null) {
                    executionTimeMs = Duration.between(
                        extractionJob.getStartTime(),
                        extractionJob.getEndTime()
                    ).toMillis();
                }
            }
        }

        return new IngestionStatus(
            jobId,
            jobExecution.getJobInstance().getJobName(),
            jobExecution.getStatus().name(),
            recordsProcessed,
            executionTimeMs
        );
    }
}
