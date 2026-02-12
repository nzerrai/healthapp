package com.healthapp.adapter.inbound.batch.pfaf;

import com.healthapp.adapter.inbound.batch.listener.JobExecutionTrackerListener;
import com.healthapp.adapter.outbound.datasource.pfaf.dto.PfafPlantResponse;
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
 * Spring Batch Job Configuration for PFAF data source.
 * Story 1.6: PFAF Source Adapter
 */
@Configuration
public class PfafJobConfiguration {

    /**
     * PFAF ingestion job.
     * Triggered via POST /api/admin/jobs/trigger/pfafIngestionJob
     * AC#1: Extracts minimum 7,000 PFAF plants with botanical names.
     * AC#2: Respects rate limits (1,000 req/hour) and implements retry logic.
     * AC#3: Validates data quality (100% with botanical names, ≥3 phytochemicals each).
     */
    @Bean
    public Job pfafIngestionJob(
            JobRepository jobRepository,
            Step pfafIngestionStep,
            JobExecutionTrackerListener listener) {
        return new JobBuilder("pfafIngestionJob", jobRepository)
            .listener(listener)
            .start(pfafIngestionStep)
            .build();
    }

    /**
     * PFAF ingestion step.
     * Chunk size of 50 items per transaction (same as USDA due to API overhead).
     * Reader: Paginated API calls to PFAF (respects rate limits)
     * Processor: Maps PfafPlantResponse → Food (domain) with validation
     * Writer: Persists Food + FoodPhytochemicals to database
     */
    @Bean
    public Step pfafIngestionStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            PfafItemReader reader,
            PfafItemProcessor processor,
            PfafItemWriter writer) {
        return new StepBuilder("pfafIngestionStep", jobRepository)
            .<PfafPlantResponse, Food>chunk(50, transactionManager)
            .reader(reader)
            .processor(processor)
            .writer(writer)
            .build();
    }
}
