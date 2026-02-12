package com.healthapp.adapter.inbound.rest;

import com.healthapp.adapter.inbound.rest.dto.JobExecutionResponse;
import com.healthapp.adapter.inbound.rest.mapper.JobResponseMapper;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for triggering Spring Batch jobs.
 * AC#2: POST /api/admin/jobs/trigger/{jobName}
 *
 * Hexagonal architecture: Inbound REST adapter
 * Depends on: JobLauncher (Spring Batch), Job beans (configured)
 */
@RestController
@RequestMapping("/api/admin/jobs")
public class JobTriggerController {

    private final JobLauncher jobLauncher;
    private final Map<String, Job> jobs;

    public JobTriggerController(JobLauncher jobLauncher, Map<String, Job> jobs) {
        this.jobLauncher = jobLauncher;
        this.jobs = jobs;
    }

    /**
     * Trigger a batch job by name.
     *
     * @param jobName Job name to execute
     * @param source Data source (optional, defaults to UNKNOWN)
     * @return HTTP 202 with JobExecutionResponse if success
     *         HTTP 400 if job not found
     *         HTTP 500 if execution fails
     */
    @PostMapping("/trigger/{jobName}")
    public ResponseEntity<JobExecutionResponse> triggerJob(
            @PathVariable String jobName,
            @RequestParam(required = false) String source) {

        // Verify job exists
        Job job = jobs.get(jobName);
        if (job == null) {
            return ResponseEntity.badRequest().build();
        }

        // Create parameters with unique timestamp to avoid duplicate executions
        JobParameters parameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .addString("source", source != null ? source : "UNKNOWN")
            .toJobParameters();

        try {
            JobExecution execution = jobLauncher.run(job, parameters);

            JobExecutionResponse response = JobResponseMapper.toExecutionResponse(execution);

            return ResponseEntity.accepted().body(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
