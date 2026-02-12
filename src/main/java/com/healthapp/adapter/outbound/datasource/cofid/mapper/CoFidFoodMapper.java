package com.healthapp.adapter.outbound.datasource.cofid.mapper;

import com.healthapp.adapter.outbound.datasource.cofid.dto.CoFidFoodResponse;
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
 */
@Component
public class CoFidFoodMapper {

    private static final Logger logger = LoggerFactory.getLogger(CoFidFoodMapper.class);
    private final NutrientRepository nutrientRepository;
    private final CoFidNutrientMapper nutrientMapper;

    public CoFidFoodMapper(NutrientRepository nutrientRepository, CoFidNutrientMapper nutrientMapper) {
        this.nutrientRepository = nutrientRepository;
        this.nutrientMapper = nutrientMapper;
    }

    /**
     * Convert CoFID FoodResponse DTO to domain Food model.
     */
    public Food toDomainFood(CoFidFoodResponse cofidFood) {
        if (cofidFood == null || cofidFood.getFoodName() == null) {
            return null;
        }

        Food food = new Food();
        food.setName(cofidFood.getFoodName());
        food.setSource("COFID");
        food.setExtractionDate(LocalDateTime.now());

        // Store CoFID food code in metadata
        java.util.Map<String, Object> metadata = new java.util.HashMap<>();
        metadata.put("cofidCode", cofidFood.getFoodCode());
        metadata.put("source", "COFID");
        food.setMetadata(metadata);

        // Map nutrients (Energy, macros, micros)
        List<FoodNutrient> nutrients = mapNutrients(cofidFood);
        food.setNutrients(nutrients);

        logger.debug("Mapped CoFID food '{}': {} nutrients", food.getName(), nutrients.size());
        return food;
    }

    /**
     * Map CoFID nutrient values to domain FoodNutrient objects.
     */
    private List<FoodNutrient> mapNutrients(CoFidFoodResponse cofidFood) {
        List<FoodNutrient> nutrients = new ArrayList<>();

        // Energy (kCal) - prefer kcal over kJ
        if (cofidFood.getEnergyKcal() != null && cofidFood.getEnergyKcal() > 0) {
            Optional<Nutrient> energyNutrient = nutrientRepository.findByInfoodsCode("ENERC_KCAL");
            if (energyNutrient.isPresent()) {
                FoodNutrient fn = new FoodNutrient();
                fn.setNutrient(energyNutrient.get());
                fn.setValue(cofidFood.getEnergyKcal());
                fn.setSource("COFID");
                fn.setConfidence(1.0);
                nutrients.add(fn);
            }
        } else if (cofidFood.getEnergyKj() != null && cofidFood.getEnergyKj() > 0) {
            // Convert kJ to kcal if kcal not available
            Optional<Nutrient> energyNutrient = nutrientRepository.findByInfoodsCode("ENERC_KCAL");
            if (energyNutrient.isPresent()) {
                FoodNutrient fn = new FoodNutrient();
                fn.setNutrient(energyNutrient.get());
                fn.setValue(cofidFood.getEnergyKj() / 4.184);  // Convert kJ to kcal
                fn.setSource("COFID");
                fn.setConfidence(0.95);  // Lower confidence for converted value
                nutrients.add(fn);
            }
        }

        // Protein
        if (cofidFood.getProtein() != null) {
            FoodNutrient fn = createFoodNutrient("PROT", cofidFood.getProtein());
            if (fn != null) nutrients.add(fn);
        }

        // Fat
        if (cofidFood.getFat() != null) {
            FoodNutrient fn = createFoodNutrient("FAT", cofidFood.getFat());
            if (fn != null) nutrients.add(fn);
        }

        // Carbohydrate
        if (cofidFood.getCarbohydrate() != null) {
            FoodNutrient fn = createFoodNutrient("CHOCDF", cofidFood.getCarbohydrate());
            if (fn != null) nutrients.add(fn);
        }

        // Fiber
        if (cofidFood.getFiber() != null) {
            FoodNutrient fn = createFoodNutrient("FIBTG", cofidFood.getFiber());
            if (fn != null) nutrients.add(fn);
        }

        // Micronutrients
        if (cofidFood.getCalcium() != null) {
            FoodNutrient fn = createFoodNutrient("CA", cofidFood.getCalcium());
            if (fn != null) nutrients.add(fn);
        }
        if (cofidFood.getIron() != null) {
            FoodNutrient fn = createFoodNutrient("FE", cofidFood.getIron());
            if (fn != null) nutrients.add(fn);
        }
        if (cofidFood.getVitaminA() != null) {
            FoodNutrient fn = createFoodNutrient("VITA_RAE", cofidFood.getVitaminA());
            if (fn != null) nutrients.add(fn);
        }
        if (cofidFood.getVitaminC() != null) {
            FoodNutrient fn = createFoodNutrient("VITC", cofidFood.getVitaminC());
            if (fn != null) nutrients.add(fn);
        }
        if (cofidFood.getVitaminD() != null) {
            FoodNutrient fn = createFoodNutrient("VITD", cofidFood.getVitaminD());
            if (fn != null) nutrients.add(fn);
        }

        return nutrients;
    }

    /**
     * Helper to create a FoodNutrient from INFOODS code and value.
     */
    private FoodNutrient createFoodNutrient(String infoodsCode, Double value) {
        Optional<Nutrient> nutrient = nutrientRepository.findByInfoodsCode(infoodsCode);
        if (nutrient.isPresent()) {
            FoodNutrient fn = new FoodNutrient();
            fn.setNutrient(nutrient.get());
            fn.setValue(value);
            fn.setSource("COFID");
            fn.setConfidence(1.0);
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

        // Must have energy value
        boolean hasEnergy = food.getNutrients().stream()
            .anyMatch(fn -> fn.getNutrient() != null &&
                     "ENERC_KCAL".equals(fn.getNutrient().getInfoodsCode()));

        if (!hasEnergy) {
            logger.debug("Food '{}' missing energy value", food.getName());
            return false;
        }

        // Must have at least one macronutrient
        boolean hasMacro = food.getNutrients().stream()
            .anyMatch(fn -> fn.getNutrient() != null &&
                     ("PROT".equals(fn.getNutrient().getInfoodsCode()) ||
                      "FAT".equals(fn.getNutrient().getInfoodsCode()) ||
                      "CHOCDF".equals(fn.getNutrient().getInfoodsCode())));

        return hasMacro;
    }
}
