package com.healthapp.adapter.inbound.batch.ciqual;

import com.healthapp.adapter.inbound.batch.listener.JobExecutionTrackerListener;
import com.healthapp.adapter.outbound.datasource.ciqual.dto.CiqualFoodRow;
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
 * Spring Batch Job Configuration for Ciqual-ANSES data source.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 * AC#1: Téléchargement et Parsing des Données Ciqual OpenData
 * AC#4: Tracking d'Exécution et Métriques
 */
@Configuration
public class CiqualJobConfiguration {

    /**
     * Ciqual ingestion job.
     * Triggered via POST /api/admin/jobs/trigger/ciqualIngestionJob
     * AC#4: Job execution details logged to extraction_jobs.
     */
    @Bean
    public Job ciqualIngestionJob(
            JobRepository jobRepository,
            Step ciqualIngestionStep,
            JobExecutionTrackerListener listener) {
        return new JobBuilder("ciqualIngestionJob", jobRepository)
            .listener(listener) // Story 1.2: Reuse listener for automatic tracking
            .start(ciqualIngestionStep)
            .build();
    }

    /**
     * Ciqual ingestion step.
     * AC#1: Chunk size of 100 items per transaction.
     * Reader: Downloads Excel, parses to CiqualFoodRow
     * Processor: Maps CiqualFoodRow → Food (domain)
     * Writer: Persists Food to database
     */
    @Bean
    public Step ciqualIngestionStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            CiqualItemReader reader,
            CiqualItemProcessor processor,
            CiqualItemWriter writer) {
        return new StepBuilder("ciqualIngestionStep", jobRepository)
            .<CiqualFoodRow, Food>chunk(100, transactionManager) // 100 items per chunk
            .reader(reader)
            .processor(processor)
            .writer(writer)
            .build();
    }
}
