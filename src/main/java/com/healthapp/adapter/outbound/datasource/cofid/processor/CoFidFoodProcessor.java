package com.healthapp.adapter.outbound.datasource.cofid.processor;

import com.healthapp.adapter.outbound.datasource.cofid.dto.CoFidFoodResponse;
import com.healthapp.adapter.outbound.datasource.cofid.mapper.CoFidFoodMapper;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.port.outbound.DuplicateDetectionPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

/**
 * Spring Batch ItemProcessor for CoFID foods.
 * Converts DTO to domain Food and validates data.
 * Story 1.5: CNF & CoFID Adapters - AC#1, AC#3
 */
@Component
public class CoFidFoodProcessor implements ItemProcessor<CoFidFoodResponse, Food> {

    private static final Logger logger = LoggerFactory.getLogger(CoFidFoodProcessor.class);

    private final CoFidFoodMapper cofidFoodMapper;
    private final DuplicateDetectionPort duplicateDetector;

    public CoFidFoodProcessor(CoFidFoodMapper cofidFoodMapper, DuplicateDetectionPort duplicateDetector) {
        this.cofidFoodMapper = cofidFoodMapper;
        this.duplicateDetector = duplicateDetector;
    }

    /**
     * Process CoFID food DTO: convert to domain model and validate.
     * Skips invalid foods and logs them.
     *
     * @param cofidFood CoFID food DTO from CSV
     * @return Validated domain Food object, or null if invalid
     */
    @Override
    public Food process(CoFidFoodResponse cofidFood) {
        if (cofidFood == null) {
            return null;
        }

        try {
            // Convert DTO to domain Food
            Food food = cofidFoodMapper.toDomainFood(cofidFood);

            // Validate food has required data (AC#3)
            if (!cofidFoodMapper.isValid(food)) {
                logger.debug("Skipping invalid CoFID food: {} - missing energy or macronutrients", cofidFood.getFoodName());
                return null;
            }

            logger.debug("Processed CoFID food: {} with {} nutrients", food.getName(), food.getNutrients().size());
            return food;

        } catch (Exception e) {
            logger.error("Error processing CoFID food: {}", cofidFood.getFoodName(), e);
            return null;
        }
    }
}
