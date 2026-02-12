package com.healthapp.integration;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.*;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test for Spring Batch JobRepository persistence.
 * Tests AC#1: JDBC-based JobRepository persists metadata to database.
 *
 * Verifies that job execution metadata is correctly stored in Spring Batch tables.
 */
@SpringBootTest
@Testcontainers
class JobRepositoryIntegrationTest {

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
    private JobExplorer jobExplorer;

    @Autowired
    private Map<String, Job> jobs;

    @Test
    void shouldPersistJobExecution() throws Exception {
        // Given
        Job sampleJob = jobs.get("sampleJob");
        JobParameters parameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .addString("source", "CIQUAL")
            .toJobParameters();

        // When
        JobExecution execution = jobLauncher.run(sampleJob, parameters);

        // Wait for completion
        while (execution.isRunning()) {
            Thread.sleep(100);
        }

        // Then - verify JobRepository persisted metadata
        Long executionId = execution.getId();
        assertThat(executionId).isNotNull();

        // Query JobExplorer to verify persistence
        JobExecution persistedExecution = jobExplorer.getJobExecution(executionId);
        assertThat(persistedExecution).isNotNull();
        assertThat(persistedExecution.getJobInstance().getJobName()).isEqualTo("sampleJob");
        assertThat(persistedExecution.getStatus()).isEqualTo(BatchStatus.COMPLETED);

        // Verify job parameters persisted
        String source = persistedExecution.getJobParameters().getString("source");
        assertThat(source).isEqualTo("CIQUAL");

        // Verify step execution persisted
        assertThat(persistedExecution.getStepExecutions()).isNotEmpty();
        StepExecution stepExecution = persistedExecution.getStepExecutions().iterator().next();
        assertThat(stepExecution.getStepName()).isEqualTo("sampleStep");
        assertThat(stepExecution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
    }
}
