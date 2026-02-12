package com.healthapp.adapter.inbound.batch.listener;

import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.domain.model.ExtractionStatus;
import com.healthapp.domain.port.outbound.ExtractionJobRepository;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.Duration;
import java.util.List;

/**
 * Spring Batch JobExecutionListener that tracks job execution in extraction_jobs table.
 * AC#4: Log job execution details (start/end times, status, errors) to extraction_jobs
 *
 * Hexagonal architecture: Inbound batch adapter
 * Depends on: ExtractionJobRepository (domain port)
 */
@Component
public class JobExecutionTrackerListener implements JobExecutionListener {

    private final ExtractionJobRepository extractionJobRepository;

    public JobExecutionTrackerListener(ExtractionJobRepository extractionJobRepository) {
        this.extractionJobRepository = extractionJobRepository;
    }

    /**
     * Before job execution: Create extraction_jobs record with RUNNING status.
     * Store extraction job ID in execution context for afterJob() callback.
     */
    @Override
    public void beforeJob(JobExecution jobExecution) {
        // Get source from job parameters
        String source = jobExecution.getJobParameters()
            .getString("source", "UNKNOWN");

        // Create domain model
        ExtractionJob job = new ExtractionJob();
        job.setSource(source);
        job.setStatus(ExtractionStatus.IN_PROGRESS);
        job.setStartTime(LocalDateTime.now());
        job.setRecordsProcessed(0);
        job.setRecordsFailed(0);

        // Save to database via domain repository port
        ExtractionJob saved = extractionJobRepository.save(job);

        // Store extraction job ID in execution context for later retrieval
        jobExecution.getExecutionContext().putLong("extractionJobId", saved.getId());
    }

    /**
     * After job execution: Update extraction_jobs record with final status, end time, errors.
     * Calculate execution time and update metrics.
     */
    @Override
    public void afterJob(JobExecution jobExecution) {
        // Retrieve extraction job ID from execution context
        Long extractionJobId = jobExecution.getExecutionContext()
            .getLong("extractionJobId", -1L);

        if (extractionJobId == -1L) {
            // Shouldn't happen, but log error and return
            System.err.println("ERROR: extractionJobId not found in execution context");
            return;
        }

        // Find existing extraction job
        ExtractionJob job = extractionJobRepository.findById(extractionJobId)
            .orElseThrow(() -> new IllegalStateException(
                "ExtractionJob not found for ID: " + extractionJobId
            ));

        // Update end time and status
        job.setEndTime(LocalDateTime.now());

        // Determine final status
        if (jobExecution.getStatus().isUnsuccessful()) {
            job.setStatus(ExtractionStatus.FAILED);

            // Capture error details
            List<Throwable> exceptions = jobExecution.getAllFailureExceptions();
            if (!exceptions.isEmpty()) {
                Throwable firstException = exceptions.get(0);
                job.setErrorLog(formatException(firstException));
            }
        } else {
            job.setStatus(ExtractionStatus.COMPLETED);
        }

        // Calculate execution time in milliseconds
        if (job.getStartTime() != null && job.getEndTime() != null) {
            long executionTimeMs = Duration.between(job.getStartTime(), job.getEndTime())
                .toMillis();
            job.setExecutionTimeMs(executionTimeMs);
        }

        // Update records processed from step execution (if available)
        jobExecution.getStepExecutions().forEach(stepExecution -> {
            long writeCount = stepExecution.getWriteCount();
            int currentProcessed = job.getRecordsProcessed() != null ? job.getRecordsProcessed() : 0;
            job.setRecordsProcessed(currentProcessed + (int) writeCount);
        });

        // Save updated job
        extractionJobRepository.save(job);
    }

    /**
     * Format exception with stack trace for error_log field.
     */
    private String formatException(Throwable exception) {
        StringBuilder sb = new StringBuilder();

        // Exception message
        sb.append("[").append(exception.getClass().getSimpleName()).append("] ");
        sb.append(exception.getMessage()).append("\n\n");

        // Stack trace
        sb.append("Stack Trace:\n");
        for (StackTraceElement element : exception.getStackTrace()) {
            sb.append("  at ").append(element.toString()).append("\n");
        }

        // Caused by (if present)
        Throwable cause = exception.getCause();
        if (cause != null && cause != exception) {
            sb.append("\nCaused by: ").append(cause.getClass().getSimpleName());
            sb.append(": ").append(cause.getMessage()).append("\n");

            for (StackTraceElement element : cause.getStackTrace()) {
                sb.append("  at ").append(element.toString()).append("\n");
            }
        }

        return sb.toString();
    }
}
