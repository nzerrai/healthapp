package com.healthapp.config;

import com.healthapp.domain.port.inbound.ExtractionJobManagementUseCase;
import com.healthapp.domain.port.inbound.FoodManagementUseCase;
import com.healthapp.domain.port.outbound.ExtractionJobRepository;
import com.healthapp.domain.port.outbound.FoodRepository;
import com.healthapp.domain.service.ExtractionJobManagementService;
import com.healthapp.domain.service.FoodManagementService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring configuration for hexagonal architecture
 * This is where we wire domain services with their dependencies
 * Domain services remain pure - no Spring annotations in domain layer
 */
@Configuration
public class DomainConfig {

    /**
     * Configure FoodManagementUseCase bean
     * Inject the FoodRepository port (implemented by JpaFoodRepositoryAdapter)
     */
    @Bean
    public FoodManagementUseCase foodManagementUseCase(FoodRepository foodRepository) {
        return new FoodManagementService(foodRepository);
    }

    /**
     * Configure ExtractionJobManagementUseCase bean
     * Inject the ExtractionJobRepository port (implemented by JpaExtractionJobRepositoryAdapter)
     */
    @Bean
    public ExtractionJobManagementUseCase extractionJobManagementUseCase(
            ExtractionJobRepository extractionJobRepository) {
        return new ExtractionJobManagementService(extractionJobRepository);
    }
}
