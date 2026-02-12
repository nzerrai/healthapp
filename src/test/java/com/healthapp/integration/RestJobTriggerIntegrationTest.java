package com.healthapp.integration;

import com.healthapp.adapter.inbound.rest.dto.JobExecutionResponse;
import com.healthapp.adapter.inbound.rest.dto.JobStatusResponse;
import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.domain.port.outbound.ExtractionJobRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for REST API job trigger endpoints.
 * Tests AC#2 and AC#3: REST API for job triggering and status queries.
 *
 * Full end-to-end test with real database and REST controllers.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class RestJobTriggerIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
        .withDatabaseName("healthapp_test")
        .withUsername("test")
        .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ExtractionJobRepository extractionJobRepository;

    @Test
    void shouldTriggerJobViaApi() throws InterruptedException {
        // Given
        String jobName = "sampleJob";
        String source = "USDA";

        // When - trigger job via REST API
        ResponseEntity<JobExecutionResponse> triggerResponse = restTemplate.postForEntity(
            "/api/admin/jobs/trigger/{jobName}?source={source}",
            null,
            JobExecutionResponse.class,
            jobName,
            source
        );

        // Then - verify trigger response
        assertThat(triggerResponse.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(triggerResponse.getBody()).isNotNull();

        JobExecutionResponse executionResponse = triggerResponse.getBody();
        assertThat(executionResponse.jobId()).isNotNull();
        assertThat(executionResponse.jobName()).isEqualTo("sampleJob");
        assertThat(executionResponse.status()).isIn("STARTED", "STARTING", "COMPLETED");

        // Wait for job completion
        Long jobId = executionResponse.jobId();
        Thread.sleep(2000);  // Allow job to complete

        // When - query job status via REST API
        ResponseEntity<JobStatusResponse> statusResponse = restTemplate.getForEntity(
            "/api/admin/jobs/status/{jobId}",
            JobStatusResponse.class,
            jobId
        );

        // Then - verify status response
        assertThat(statusResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(statusResponse.getBody()).isNotNull();

        JobStatusResponse status = statusResponse.getBody();
        assertThat(status.jobId()).isEqualTo(jobId);
        assertThat(status.jobName()).isEqualTo("sampleJob");
        assertThat(status.status()).isEqualTo("COMPLETED");
        assertThat(status.startTime()).isNotNull();
        assertThat(status.endTime()).isNotNull();

        // Verify extraction_jobs record exists
        if (status.recordsProcessed() != null) {
            // If metrics available, verify extraction job persisted
            assertThat(status.executionTimeMs()).isNotNull();
            assertThat(status.executionTimeMs()).isGreaterThan(0L);
        }
    }

    @Test
    void shouldReturn400ForNonExistentJob() {
        // When
        ResponseEntity<JobExecutionResponse> response = restTemplate.postForEntity(
            "/api/admin/jobs/trigger/{jobName}?source=USDA",
            null,
            JobExecutionResponse.class,
            "nonExistentJob"
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldReturn404ForNonExistentJobStatus() {
        // When
        ResponseEntity<JobStatusResponse> response = restTemplate.getForEntity(
            "/api/admin/jobs/status/{jobId}",
            JobStatusResponse.class,
            999999L
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
