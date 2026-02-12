package com.healthapp.adapter.outbound.persistence;

import com.healthapp.adapter.outbound.retry.ExponentialBackoffRetryPolicy;
import com.healthapp.domain.port.outbound.DeduplicationStrategyPort;
import com.healthapp.domain.port.outbound.DuplicateDetectionPort;
import com.healthapp.domain.port.outbound.DuplicateDetectionServicePort;
import com.healthapp.domain.port.outbound.ExtractionStatisticsPort;
import com.healthapp.domain.port.outbound.FoodRepository;
import com.healthapp.domain.service.CnfPreferenceStrategy;
import com.healthapp.domain.service.DuplicateDetector;
import com.healthapp.domain.service.ExtractionStatisticsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration to wire domain services with their dependencies
 */
@Configuration
public class DomainServiceConfiguration {

    @Bean
    public ExtractionStatisticsPort extractionStatisticsPort(FoodRepository foodRepository) {
        return new ExtractionStatisticsService(foodRepository);
    }

    @Bean
    public DuplicateDetectionPort duplicateDetectionPort() {
        return new DuplicateDetector();
    }

    @Bean
    public DuplicateDetectionServicePort duplicateDetectionServicePort() {
        return new DuplicateDetector();
    }

    @Bean
    public DeduplicationStrategyPort deduplicationStrategyPort() {
        return new CnfPreferenceStrategy();
    }

    @Bean
    public ExponentialBackoffRetryPolicy exponentialBackoffRetryPolicy() {
        return new ExponentialBackoffRetryPolicy();
    }
}
