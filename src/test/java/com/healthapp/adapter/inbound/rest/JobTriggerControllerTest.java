package com.healthapp.adapter.inbound.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit test for JobTriggerController.
 * Tests REST API job triggering without Spring context.
 */
class JobTriggerControllerTest {

    private JobLauncher jobLauncher;
    private Map<String, Job> jobs;
    private JobTriggerController controller;

    @BeforeEach
    void setUp() {
        jobLauncher = mock(JobLauncher.class);
        jobs = new HashMap<>();
        controller = new JobTriggerController(jobLauncher, jobs);
    }

    @Test
    void shouldTriggerJobViaRest() throws Exception {
        // Given
        Job sampleJob = mock(Job.class);
        when(sampleJob.getName()).thenReturn("sampleJob");
        jobs.put("sampleJob", sampleJob);

        JobInstance jobInstance = new JobInstance(1L, "sampleJob");
        JobExecution jobExecution = new JobExecution(jobInstance, 1L, new JobParameters());
        jobExecution.setStatus(BatchStatus.STARTED);
        jobExecution.setStartTime(LocalDateTime.now());

        when(jobLauncher.run(eq(sampleJob), any(JobParameters.class)))
            .thenReturn(jobExecution);

        // When
        ResponseEntity<?> response = controller.triggerJob("sampleJob", "USDA");

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void shouldReturn400WhenJobNotFound() {
        // When
        ResponseEntity<?> response = controller.triggerJob("nonExistentJob", "USDA");

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldReturn500OnJobLaunchFailure() throws Exception {
        // Given
        Job sampleJob = mock(Job.class);
        when(sampleJob.getName()).thenReturn("sampleJob");
        jobs.put("sampleJob", sampleJob);

        when(jobLauncher.run(eq(sampleJob), any(JobParameters.class)))
            .thenThrow(new RuntimeException("Job launch failed"));

        // When
        ResponseEntity<?> response = controller.triggerJob("sampleJob", "USDA");

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
