package com.healthapp.adapter.outbound.datasource.canadian.processor;

import com.healthapp.adapter.outbound.datasource.canadian.dto.CnfFoodResponse;
import com.healthapp.adapter.outbound.datasource.canadian.mapper.CnfFoodMapper;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.DuplicateDetectionPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

/**
 * Spring Batch ItemProcessor for CNF foods.
 * Converts DTO to domain Food and validates data.
 * Story 1.5: CNF & CoFID Adapters - AC#1, AC#3
 */
@Component
public class CnfFoodProcessor implements ItemProcessor<CnfFoodResponse, Food> {

    private static final Logger logger = LoggerFactory.getLogger(CnfFoodProcessor.class);

    private final CnfFoodMapper cnfFoodMapper;
    private final DuplicateDetectionPort duplicateDetector;

    public CnfFoodProcessor(CnfFoodMapper cnfFoodMapper, DuplicateDetectionPort duplicateDetector) {
        this.cnfFoodMapper = cnfFoodMapper;
        this.duplicateDetector = duplicateDetector;
    }

    /**
     * Process CNF food DTO: convert to domain model and validate.
     * Skips invalid foods and logs them.
     *
     * @param cnfFood CNF food DTO from CSV
     * @return Validated domain Food object, or null if invalid
     */
    @Override
    public Food process(CnfFoodResponse cnfFood) {
        if (cnfFood == null) {
            return null;
        }

        try {
            // Convert DTO to domain Food
            Food food = cnfFoodMapper.toDomainFood(cnfFood);

            // Validate food has required data (AC#3)
            if (!cnfFoodMapper.isValid(food)) {
                logger.debug("Skipping invalid CNF food: {} - missing energy or macronutrients", cnfFood.getFoodName());
                return null;
            }

            logger.debug("Processed CNF food: {} with {} nutrients", food.getName(), food.getNutrients().size());
            return food;

        } catch (Exception e) {
            logger.error("Error processing CNF food: {}", cnfFood.getFoodName(), e);
            return null;
        }
    }
}
