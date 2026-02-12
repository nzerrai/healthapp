package com.healthapp.adapter.outbound.datasource.canadian.config;

import com.healthapp.adapter.outbound.datasource.canadian.dto.CnfFoodResponse;
import com.healthapp.adapter.outbound.datasource.canadian.processor.CnfFoodProcessor;
import com.healthapp.adapter.outbound.datasource.canadian.processor.DeduplicationItemProcessor;
import com.healthapp.adapter.outbound.datasource.canadian.reader.CnfFoodItemReader;
import com.healthapp.adapter.outbound.datasource.canadian.writer.FoodItemWriter;
import com.healthapp.adapter.outbound.datasource.cofid.dto.CoFidFoodResponse;
import com.healthapp.adapter.outbound.datasource.cofid.processor.CoFidFoodProcessor;
import com.healthapp.adapter.outbound.datasource.cofid.reader.CoFidFoodItemReader;
import com.healthapp.domain.model.Food;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.ResourceAwareItemReaderItemStream;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Spring Batch configuration for Canadian data sources (CNF & CoFID).
 * Defines jobs and steps for processing CNF and CoFID foods.
 * Story 1.5: CNF & CoFID Adapters - AC#2
 */
@Configuration
@EnableBatchProcessing
public class CanadianBatchConfiguration {

    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final CanadianDataSourceProperties properties;
    private final ResourceLoader resourceLoader;
    private final CnfFoodItemReader cnfFoodItemReader;
    private final CnfFoodProcessor cnfFoodProcessor;
    private final CoFidFoodItemReader cofidFoodItemReader;
    private final CoFidFoodProcessor cofidFoodProcessor;
    private final FoodItemWriter foodItemWriter;
    private final DeduplicationItemProcessor deduplicationItemProcessor;

    public CanadianBatchConfiguration(
        JobRepository jobRepository,
        PlatformTransactionManager transactionManager,
        CanadianDataSourceProperties properties,
        ResourceLoader resourceLoader,
        CnfFoodItemReader cnfFoodItemReader,
        CnfFoodProcessor cnfFoodProcessor,
        CoFidFoodItemReader cofidFoodItemReader,
        CoFidFoodProcessor cofidFoodProcessor,
        FoodItemWriter foodItemWriter,
        DeduplicationItemProcessor deduplicationItemProcessor) {
        this.jobRepository = jobRepository;
        this.transactionManager = transactionManager;
        this.properties = properties;
        this.resourceLoader = resourceLoader;
        this.cnfFoodItemReader = cnfFoodItemReader;
        this.cnfFoodProcessor = cnfFoodProcessor;
        this.cofidFoodItemReader = cofidFoodItemReader;
        this.cofidFoodProcessor = cofidFoodProcessor;
        this.foodItemWriter = foodItemWriter;
        this.deduplicationItemProcessor = deduplicationItemProcessor;
    }

    /**
     * Job for processing CNF foods.
     */
    @Bean
    public Job processCnfFoodsJob() {
        return new JobBuilder("processCnfFoodsJob", jobRepository)
            .start(processCnfFoodsStep())
            .build();
    }

    /**
     * Step for processing CNF foods with deduplication.
     * Chain: CnfFoodProcessor → DeduplicationItemProcessor (populates cache with CNF foods)
     */
    @Bean
    public Step processCnfFoodsStep() {
        return new StepBuilder("processCnfFoodsStep", jobRepository)
            .<CnfFoodResponse, Food>chunk(properties.getBatchSize(), transactionManager)
            .reader(cnfFoodReader())
            .processor(item -> deduplicationItemProcessor.process(cnfFoodProcessor.process(item)))
            .writer(foodItemWriter)
            .build();
    }

    /**
     * Bean for CNF food reader configured with CSV path.
     */
    @Bean
    public FlatFileItemReader<CnfFoodResponse> cnfFoodReader() {
        Resource csvResource = resourceLoader.getResource(properties.getCnf().getCsvPath());
        return cnfFoodItemReader.createReader(csvResource);
    }

    /**
     * Job for processing CoFID foods.
     */
    @Bean
    public Job processCofidFoodsJob() {
        return new JobBuilder("processCofidFoodsJob", jobRepository)
            .start(processCofidFoodsStep())
            .build();
    }

    /**
     * Step for processing CoFID foods with deduplication.
     * Chain: CoFidFoodProcessor → DeduplicationItemProcessor (finds cross-source duplicates with CNF cache)
     */
    @Bean
    public Step processCofidFoodsStep() {
        return new StepBuilder("processCofidFoodsStep", jobRepository)
            .<CoFidFoodResponse, Food>chunk(properties.getBatchSize(), transactionManager)
            .reader(cofidFoodReader())
            .processor(item -> deduplicationItemProcessor.process(cofidFoodProcessor.process(item)))
            .writer(foodItemWriter)
            .build();
    }

    /**
     * Bean for CoFID food reader configured with CSV path.
     */
    @Bean
    public FlatFileItemReader<CoFidFoodResponse> cofidFoodReader() {
        Resource csvResource = resourceLoader.getResource(properties.getCofid().getCsvPath());
        return cofidFoodItemReader.createReader(csvResource);
    }

    /**
     * Combined job that processes both CNF and CoFID foods.
     */
    @Bean
    public Job processCanadianFoodsJob() {
        return new JobBuilder("processCanadianFoodsJob", jobRepository)
            .start(processCnfFoodsStep())
            .next(processCofidFoodsStep())
            .build();
    }
}
