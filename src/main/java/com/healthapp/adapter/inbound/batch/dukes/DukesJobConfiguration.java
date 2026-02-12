package com.healthapp.adapter.inbound.batch.dukes;

import com.healthapp.adapter.inbound.batch.listener.JobExecutionTrackerListener;
import com.healthapp.adapter.outbound.datasource.dukes.dto.DukesCompoundResponse;
import com.healthapp.domain.model.Food;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.List;

/**
 * Spring Batch Job Configuration for Duke's Phytochemical Database data source.
 * Story 1.6: Duke's Source Adapter
 */
@Configuration
public class DukesJobConfiguration {

    /**
     * Duke's ingestion job.
     * Triggered via POST /api/admin/jobs/trigger/dukesIngestionJob
     * AC#1: Extracts phytochemical compounds and their plant associations.
     * AC#2: Respects rate limits (1,000 req/hour) and implements retry logic.
     * AC#3: Validates data quality (plants with ≥3 phytochemicals each).
     */
    @Bean
    public Job dukesIngestionJob(
            JobRepository jobRepository,
            Step dukesIngestionStep,
            JobExecutionTrackerListener listener) {
        return new JobBuilder("dukesIngestionJob", jobRepository)
            .listener(listener)
            .start(dukesIngestionStep)
            .build();
    }

    /**
     * Duke's ingestion step.
     * Chunk size of 50 items per transaction (same as PFAF due to API overhead).
     * Reader: Paginated API calls to Duke's (respects rate limits)
     * Processor: Maps DukesCompoundResponse → List<Food> (compounds grouped by plant)
     * Writer: Persists Food + FoodPhytochemicals to database
     *
     * Note: Processor outputs a List<Food> because one compound can be in multiple plants.
     */
    @Bean
    public Step dukesIngestionStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            DukesItemReader reader,
            DukesItemProcessor processor,
            DukesItemWriter writer) {
        return new StepBuilder("dukesIngestionStep", jobRepository)
            .<DukesCompoundResponse, List<Food>>chunk(50, transactionManager)
            .reader(reader)
            .processor(processor)
            .writer(writer)
            .build();
    }
}
