package com.healthapp.config;

import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Batch configuration with JDBC-based JobRepository.
 * Uses existing DataSource from application configuration.
 */
@Configuration
@EnableBatchProcessing
public class BatchConfiguration {
    // Spring Boot 3.x auto-configures JobRepository and JobLauncher with DataSource
    // No explicit beans needed - Spring Batch 5.x uses auto-configuration
}
