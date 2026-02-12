package com.healthapp.adapter.inbound.batch.usda;

import com.healthapp.adapter.inbound.batch.listener.JobExecutionTrackerListener;
import com.healthapp.adapter.outbound.datasource.usda.dto.UsadFoodResponse;
import com.healthapp.domain.model.Food;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Spring Batch Job Configuration for USDA FoodData Central data source.
 * Story 1.4: USDA FoodData Central Source Adapter - AC#1, AC#2, AC#3
 */
@Configuration
public class UsadJobConfiguration {

    /**
     * USDA ingestion job.
     * Triggered via POST /api/admin/jobs/trigger/usdaIngestionJob
     * AC#1: Extracts minimum 7,000 Foundation Foods with nutrients.
     * AC#2: Respects rate limits (1,000 req/hour) and implements retry logic.
     * AC#3: Validates data quality (≥95% with complete nutrient profiles).
     */
    @Bean
    public Job usdaIngestionJob(
            JobRepository jobRepository,
            Step usdaIngestionStep,
            JobExecutionTrackerListener listener) {
        return new JobBuilder("usdaIngestionJob", jobRepository)
            .listener(listener) // Story 1.2: Reuse listener for automatic tracking
            .start(usdaIngestionStep)
            .build();
    }

    /**
     * USDA ingestion step.
     * Chunk size of 50 items per transaction (smaller than Ciqual due to API overhead).
     * Reader: Paginated API calls to FDC (respects rate limits)
     * Processor: Maps UsadFoodResponse → Food (domain) with validation
     * Writer: Persists Food + FoodNutrients + FoodPhytochemicals to database
     */
    @Bean
    public Step usdaIngestionStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            UsadItemReader reader,
            UsadItemProcessor processor,
            UsadItemWriter writer) {
        return new StepBuilder("usdaIngestionStep", jobRepository)
            .<UsadFoodResponse, Food>chunk(50, transactionManager) // 50 items per chunk
            .reader(reader)
            .processor(processor)
            .writer(writer)
            .build();
    }
}
