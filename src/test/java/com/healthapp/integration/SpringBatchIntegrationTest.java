package com.healthapp.integration;

import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.domain.model.ExtractionStatus;
import com.healthapp.domain.port.outbound.ExtractionJobRepository;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static java.util.concurrent.TimeUnit.SECONDS;

/**
 * Integration test for Spring Batch job execution.
 * Tests AC#1: Configure Spring Batch with JDBC-based JobRepository.
 *
 * Uses Testcontainers for real PostgreSQL database.
 */
@SpringBootTest
@Testcontainers
class SpringBatchIntegrationTest {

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
    private JobLauncher jobLauncher;

    @Autowired
    private Map<String, Job> jobs;

    @Autowired
    private ExtractionJobRepository extractionJobRepository;

    @Test
    void shouldExecuteSimpleJob() throws Exception {
        // Given
        Job sampleJob = jobs.get("sampleJob");
        assertThat(sampleJob).isNotNull();

        JobParameters parameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .addString("source", "USDA")
            .toJobParameters();

        // When
        JobExecution execution = jobLauncher.run(sampleJob, parameters);

        // Wait for job to complete (async execution possible)
        await().atMost(10, SECONDS)
            .until(() -> execution.getStatus().isUnsuccessful() || !execution.isRunning());

        // Then
        assertThat(execution.getStatus().name()).isEqualTo("COMPLETED");
        assertThat(execution.getJobInstance().getJobName()).isEqualTo("sampleJob");

        // Verify extraction_jobs record created
        Long extractionJobId = execution.getExecutionContext()
            .getLong("extractionJobId", -1L);
        assertThat(extractionJobId).isNotEqualTo(-1L);

        ExtractionJob extractionJob = extractionJobRepository.findById(extractionJobId)
            .orElseThrow();
        assertThat(extractionJob.getSource()).isEqualTo("USDA");
        assertThat(extractionJob.getStatus()).isEqualTo(ExtractionStatus.COMPLETED);
        assertThat(extractionJob.getStartTime()).isNotNull();
        assertThat(extractionJob.getEndTime()).isNotNull();
    }
}
