package com.healthapp.adapter.outbound.datasource.canadian.config;

import com.healthapp.adapter.outbound.datasource.canadian.dto.CofidFoodResponse;
import com.healthapp.adapter.outbound.datasource.canadian.processor.CofidFoodProcessor;
import com.healthapp.adapter.outbound.datasource.canadian.reader.CofidFoodItemReader;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.FoodRepository;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Spring Batch configuration for CoFID (UK Food Standards Authority) data ingestion.
 * Story 1.5: CNF & CoFID Adapters - AC#1, AC#3
 *
 * Defines:
 * - CoFID ingestion job with single step
 * - Reader: CofidFoodItemReader (CSV parsing)
 * - Processor: CofidFoodProcessor (DTO→Domain + validation)
 * - Writer: Generic FoodItemWriter (persistence)
 * - Chunk size: 50 items per transaction
 *
 * Job triggered via: POST /api/admin/jobs/trigger/cofidIngestionJob
 */
@Configuration
@ConditionalOnProperty(name = "canadian.datasource.cofid.enabled", havingValue = "true", matchIfMissing = true)
public class CofidJobConfiguration {

    /**
     * Create FlatFileItemReader for CoFID CSV files.
     * Scoped to job step to avoid re-use across multiple jobs.
     */
    @Bean
    @StepScope
    public FlatFileItemReader<CofidFoodResponse> cofidItemReader(
            CofidFoodItemReader cofidFoodItemReader,
            @Value("#{jobParameters['cofidFilePath']}") Resource csvResource) {
        return cofidFoodItemReader.createReader(csvResource);
    }

    /**
     * CoFID ingestion job definition.
     * Executes single step: read CSV → process → write to DB.
     */
    @Bean
    public Job cofidIngestionJob(JobRepository jobRepository, Step cofidStep) {
        return new JobBuilder("cofidIngestionJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .start(cofidStep)
                .build();
    }

    /**
     * Processing step for CoFID foods.
     * Chunk size: 50 items (balances API overhead with transaction isolation).
     */
    @Bean
    public Step cofidStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            FlatFileItemReader<CofidFoodResponse> cofidItemReader,
            CofidFoodProcessor cofidProcessor,
            FoodRepository foodRepository) {

        // Generic writer that persists Food domain objects
        ItemWriter<Food> foodWriter = foods -> {
            foods.forEach(food -> foodRepository.save(food));
        };

        return new StepBuilder("cofidStep", jobRepository)
                .<CofidFoodResponse, Food>chunk(50, transactionManager)
                .reader(cofidItemReader)
                .processor(cofidProcessor)
                .writer(foodWriter)
                .faultTolerant()
                .skipLimit(100)
                .skip(Exception.class)
                .build();
    }
}
