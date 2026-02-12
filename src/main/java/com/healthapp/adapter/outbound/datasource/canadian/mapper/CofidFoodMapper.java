package com.healthapp.adapter.outbound.datasource.canadian.mapper;

import com.healthapp.adapter.outbound.datasource.canadian.dto.CofidFoodResponse;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.model.FoodNutrient;
import com.healthapp.domain.model.Nutrient;
import com.healthapp.domain.port.outbound.NutrientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Mapper from CoFID FoodResponse DTO to domain Food model.
 * Story 1.5: CNF & CoFID Adapters - AC#1, AC#3
 *
 * Handles CoFID-specific data characteristics:
 * - Wildcard values (N, *, N/A) treated as missing
 * - UK nutrient codes mapped to INFOODS standards
 * - Data quality indicators used for confidence scores
 */
@Component
public class CofidFoodMapper {

    private static final Logger logger = LoggerFactory.getLogger(CofidFoodMapper.class);
    private final NutrientRepository nutrientRepository;
    private final CofidNutrientMapper nutrientMapper;

    public CofidFoodMapper(NutrientRepository nutrientRepository, CofidNutrientMapper nutrientMapper) {
        this.nutrientRepository = nutrientRepository;
        this.nutrientMapper = nutrientMapper;
    }

    /**
     * Convert CoFID FoodResponse DTO to domain Food model.
     */
    public Food toDomainFood(CofidFoodResponse cofidFood) {
        if (cofidFood == null || cofidFood.getFoodName() == null) {
            return null;
        }

        Food food = new Food();
        food.setName(cofidFood.getFoodName());
        food.setSource("COFID");
        food.setExtractionDate(LocalDateTime.now());

        // Store CoFID food code and data quality in metadata
        java.util.Map<String, Object> metadata = new java.util.HashMap<>();
        metadata.put("cofidCode", cofidFood.getFoodCode());
        metadata.put("source", "COFID");
        metadata.put("dataQuality", cofidFood.getDataQuality());
        food.setMetadata(metadata);

        // Map nutrients (Energy, macros, micros)
        List<FoodNutrient> nutrients = mapNutrients(cofidFood);
        food.setNutrients(nutrients);

        logger.debug("Mapped CoFID food '{}': {} nutrients (quality: {})",
                food.getName(), nutrients.size(), cofidFood.getDataQuality());

        return food;
    }

    /**
     * Map CoFID nutrient values to domain FoodNutrient objects.
     * Handles wildcard values and UK→INFOODS code mapping.
     */
    private List<FoodNutrient> mapNutrients(CofidFoodResponse cofidFood) {
        List<FoodNutrient> nutrients = new ArrayList<>();

        // Determine confidence based on data quality
        double confidence = nutrientMapper.isGoodDataQuality(cofidFood.getDataQuality()) ? 0.9 : 0.7;

        // Energy (kcal) - CoFID uses kcal as primary source
        if (cofidFood.getEnergyKcal() != null && cofidFood.getEnergyKcal() > 0) {
            Optional<Nutrient> energyNutrient = nutrientRepository.findByInfoodsCode("ENERC_KCAL");
            if (energyNutrient.isPresent()) {
                FoodNutrient fn = new FoodNutrient();
                fn.setNutrient(energyNutrient.get());
                fn.setValue(cofidFood.getEnergyKcal());
                fn.setSource("COFID");
                fn.setConfidence(confidence);
                nutrients.add(fn);
            }
        }

        // Macronutrients
        if (cofidFood.getProtein() != null) {
            FoodNutrient fn = createFoodNutrient("PROT", cofidFood.getProtein(), confidence);
            if (fn != null) nutrients.add(fn);
        }

        if (cofidFood.getFat() != null) {
            FoodNutrient fn = createFoodNutrient("FAT", cofidFood.getFat(), confidence);
            if (fn != null) nutrients.add(fn);
        }

        if (cofidFood.getCarbohydrate() != null) {
            FoodNutrient fn = createFoodNutrient("CHOCDF", cofidFood.getCarbohydrate(), confidence);
            if (fn != null) nutrients.add(fn);
        }

        if (cofidFood.getFiber() != null) {
            FoodNutrient fn = createFoodNutrient("FIBTG", cofidFood.getFiber(), confidence);
            if (fn != null) nutrients.add(fn);
        }

        // Micronutrients
        if (cofidFood.getVitaminA() != null) {
            FoodNutrient fn = createFoodNutrient("VITA_RAE", cofidFood.getVitaminA(), confidence);
            if (fn != null) nutrients.add(fn);
        }

        if (cofidFood.getVitaminC() != null) {
            FoodNutrient fn = createFoodNutrient("VITC", cofidFood.getVitaminC(), confidence);
            if (fn != null) nutrients.add(fn);
        }

        if (cofidFood.getVitaminD() != null) {
            FoodNutrient fn = createFoodNutrient("VITD", cofidFood.getVitaminD(), confidence);
            if (fn != null) nutrients.add(fn);
        }

        if (cofidFood.getIron() != null) {
            FoodNutrient fn = createFoodNutrient("FE", cofidFood.getIron(), confidence);
            if (fn != null) nutrients.add(fn);
        }

        if (cofidFood.getCalcium() != null) {
            FoodNutrient fn = createFoodNutrient("CA", cofidFood.getCalcium(), confidence);
            if (fn != null) nutrients.add(fn);
        }

        if (cofidFood.getSodium() != null) {
            FoodNutrient fn = createFoodNutrient("NA", cofidFood.getSodium(), confidence);
            if (fn != null) nutrients.add(fn);
        }

        return nutrients;
    }

    /**
     * Helper to create a FoodNutrient from INFOODS code and value.
     */
    private FoodNutrient createFoodNutrient(String infoodsCode, Double value, double confidence) {
        if (value == null || value <= 0) {
            return null;
        }

        Optional<Nutrient> nutrient = nutrientRepository.findByInfoodsCode(infoodsCode);
        if (nutrient.isPresent()) {
            FoodNutrient fn = new FoodNutrient();
            fn.setNutrient(nutrient.get());
            fn.setValue(value);
            fn.setSource("COFID");
            fn.setConfidence(confidence);
            return fn;
        }

        return null;
    }

    /**
     * Validate that food has minimum required data.
     * AC#3: ≥90% with energy, ≥85% with micronutrients
     */
    public boolean isValid(Food food) {
        if (food == null || food.getName() == null || food.getNutrients() == null) {
            return false;
        }

        // Must have at least energy value
        boolean hasEnergy = food.getNutrients().stream()
                .anyMatch(fn -> fn.getNutrient().getInfoodsCode().equals("ENERC_KCAL"));

        return hasEnergy;
    }
}
