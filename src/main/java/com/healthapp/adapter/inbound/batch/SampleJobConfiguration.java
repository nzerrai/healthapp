package com.healthapp.adapter.inbound.batch;

import com.healthapp.adapter.inbound.batch.listener.JobExecutionTrackerListener;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Sample job configuration for testing Spring Batch integration.
 * Creates a simple job with one tasklet step.
 */
@Configuration
public class SampleJobConfiguration {

    @Bean
    public Job sampleJob(
        JobRepository jobRepository,
        Step sampleStep,
        JobExecutionTrackerListener listener
    ) {
        return new JobBuilder("sampleJob", jobRepository)
            .listener(listener)
            .start(sampleStep)
            .build();
    }

    @Bean
    public Step sampleStep(JobRepository jobRepository,
                          PlatformTransactionManager transactionManager) {
        return new StepBuilder("sampleStep", jobRepository)
            .tasklet((contribution, chunkContext) -> {
                // Simple tasklet for testing
                Long time = chunkContext.getStepContext()
                    .getStepExecution()
                    .getJobExecution()
                    .getJobParameters()
                    .getLong("time");

                System.out.println("Executing sample step at time: " + time);
                return RepeatStatus.FINISHED;
            }, transactionManager)
            .build();
    }
}
