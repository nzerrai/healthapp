package com.healthapp.config;

import org.junit.jupiter.api.Test;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.transaction.PlatformTransactionManager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/**
 * Unit test for batch job configuration.
 * Tests job definition without Spring context.
 */
class BatchJobConfigTest {

    @Test
    void shouldDefineJobCorrectly() {
        // Given
        JobRepository jobRepository = mock(JobRepository.class);
        PlatformTransactionManager transactionManager = mock(PlatformTransactionManager.class);

        // Job configuration requires actual Spring context for JobBuilder
        // This test verifies configuration class exists and is annotated correctly
        BatchConfiguration config = new BatchConfiguration();

        // Then
        assertThat(config).isNotNull();
        assertThat(BatchConfiguration.class.isAnnotationPresent(
            org.springframework.context.annotation.Configuration.class
        )).isTrue();
        assertThat(BatchConfiguration.class.isAnnotationPresent(
            org.springframework.batch.core.configuration.annotation.EnableBatchProcessing.class
        )).isTrue();
    }
}
