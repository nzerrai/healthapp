package com.healthapp.adapter.inbound.rest;

import com.healthapp.adapter.inbound.rest.dto.JobStatusResponse;
import com.healthapp.adapter.inbound.rest.mapper.JobResponseMapper;
import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.domain.port.outbound.ExtractionJobRepository;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for querying job execution status.
 * AC#3: GET /api/admin/jobs/status/{jobId}
 *
 * Hexagonal architecture: Inbound REST adapter
 * Depends on: JobExplorer (Spring Batch), ExtractionJobRepository (domain port)
 */
@RestController
@RequestMapping("/api/admin/jobs")
public class JobStatusController {

    private final JobExplorer jobExplorer;
    private final ExtractionJobRepository extractionJobRepository;

    public JobStatusController(
        JobExplorer jobExplorer,
        ExtractionJobRepository extractionJobRepository
    ) {
        this.jobExplorer = jobExplorer;
        this.extractionJobRepository = extractionJobRepository;
    }

    /**
     * Query job execution status by Spring Batch job execution ID.
     *
     * @param jobId Spring Batch job execution ID
     * @return HTTP 200 with JobStatusResponse if found
     *         HTTP 404 if job execution not found
     */
    @GetMapping("/status/{jobId}")
    public ResponseEntity<JobStatusResponse> getJobStatus(@PathVariable Long jobId) {
        // Get job execution from Spring Batch metadata
        JobExecution jobExecution = jobExplorer.getJobExecution(jobId);

        if (jobExecution == null) {
            return ResponseEntity.notFound().build();
        }

        // Get extraction job ID from execution context (stored by listener)
        Long extractionJobId = jobExecution.getExecutionContext()
            .getLong("extractionJobId", -1L);

        if (extractionJobId == -1L) {
            // Job execution exists but listener hasn't stored extraction job ID yet
            // Return basic info from Spring Batch only
            return ResponseEntity.ok(new JobStatusResponse(
                jobId,
                jobExecution.getJobInstance().getJobName(),
                jobExecution.getStatus().name(),
                jobExecution.getStartTime(),
                jobExecution.getEndTime(),
                null,  // recordsProcessed not available
                null   // executionTimeMs not available
            ));
        }

        // Get detailed info from extraction_jobs table
        ExtractionJob extractionJob = extractionJobRepository.findById(extractionJobId)
            .orElse(null);

        if (extractionJob == null) {
            // Shouldn't happen, but handle gracefully
            return ResponseEntity.notFound().build();
        }

        JobStatusResponse response = JobResponseMapper.toStatusResponse(
            extractionJob,
            jobId,
            jobExecution.getJobInstance().getJobName()
        );

        return ResponseEntity.ok(response);
    }
}
