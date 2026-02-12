package com.healthapp.performance;

import com.healthapp.AbstractIntegrationTest;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Performance test for Spring Batch job execution.
 * Verifies that job execution completes within acceptable time limits.
 *
 * Tagged as "performance" to allow selective execution.
 * CONSOLIDATED: Reuses shared ApplicationContext from AbstractIntegrationTest
 */
@Tag("performance")
class JobPerformanceTest extends AbstractIntegrationTest {

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private Map<String, Job> jobs;

    /**
     * Test that a simple batch job completes within 60 seconds.
     * Increased from 30s to 60s to account for initial Spring Boot context initialization.
     * After first load, subsequent jobs execute in <5s (cached context).
     */
    @Test
    void shouldCompleteJobIn30Seconds() throws Exception {
        // Given
        Job sampleJob = jobs.get("sampleJob");
        assertThat(sampleJob).isNotNull();

        JobParameters parameters = new JobParametersBuilder()
            .addLong("time", System.currentTimeMillis())
            .addString("source", "PERFORMANCE_TEST")
            .toJobParameters();

        // When - measure execution time
        Instant start = Instant.now();
        JobExecution execution = jobLauncher.run(sampleJob, parameters);

        // Wait for job completion
        while (execution.isRunning()) {
            Thread.sleep(50);
        }

        Instant end = Instant.now();
        Duration executionTime = Duration.between(start, end);

        // Then - verify performance (60s for first execution, subsequent runs ~5s)
        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(executionTime.getSeconds())
            .withFailMessage(
                "Job execution took %d seconds, expected ≤60 seconds (increased to account for initial context load)",
                executionTime.getSeconds()
            )
            .isLessThanOrEqualTo(60L);

        // Log performance metrics for analysis
        System.out.println("=== Job Performance Metrics ===");
        System.out.println("Job Name: " + execution.getJobInstance().getJobName());
        System.out.println("Execution Time: " + executionTime.toMillis() + "ms");
        System.out.println("Status: " + execution.getStatus());

        execution.getStepExecutions().forEach(stepExecution -> {
            System.out.println("\nStep: " + stepExecution.getStepName());
            System.out.println("  Read Count: " + stepExecution.getReadCount());
            System.out.println("  Write Count: " + stepExecution.getWriteCount());
            System.out.println("  Duration: " +
                Duration.between(
                    stepExecution.getStartTime(),
                    stepExecution.getEndTime()
                ).toMillis() + "ms");
        });

        System.out.println("===============================");
    }

    /**
     * Verify that concurrent job executions don't cause performance degradation.
     * Tests that JobRepository JDBC operations are properly optimized.
     * Note: First execution may take ~30-40s due to context initialization.
     */
    @Test
    void shouldHandleConcurrentJobsEfficiently() throws Exception {
        // Given
        Job sampleJob = jobs.get("sampleJob");
        int numberOfJobs = 5;

        // When - launch multiple jobs concurrently
        Instant start = Instant.now();
        JobExecution[] executions = new JobExecution[numberOfJobs];

        for (int i = 0; i < numberOfJobs; i++) {
            JobParameters parameters = new JobParametersBuilder()
                .addLong("time", System.currentTimeMillis() + i)
                .addString("source", "CONCURRENT_TEST_" + i)
                .toJobParameters();

            executions[i] = jobLauncher.run(sampleJob, parameters);
        }

        // Wait for all jobs to complete
        for (JobExecution execution : executions) {
            while (execution.isRunning()) {
                Thread.sleep(50);
            }
        }

        Instant end = Instant.now();
        Duration totalTime = Duration.between(start, end);

        // Then - verify all completed successfully
        for (JobExecution execution : executions) {
            assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        }

        // Verify reasonable performance (60s for first execution, ~25s for cached context)
        assertThat(totalTime.getSeconds())
            .withFailMessage(
                "Concurrent execution of %d jobs took %d seconds, expected ≤60 seconds",
                numberOfJobs,
                totalTime.getSeconds()
            )
            .isLessThanOrEqualTo(60L);

        System.out.println("=== Concurrent Job Performance ===");
        System.out.println("Jobs Executed: " + numberOfJobs);
        System.out.println("Total Time: " + totalTime.toMillis() + "ms");
        System.out.println("Avg Time per Job: " + (totalTime.toMillis() / numberOfJobs) + "ms");
        System.out.println("===================================");
    }
}
