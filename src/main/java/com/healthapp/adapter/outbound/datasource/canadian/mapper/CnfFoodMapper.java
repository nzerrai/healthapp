package com.healthapp.adapter.outbound.datasource.canadian.mapper;

import com.healthapp.adapter.outbound.datasource.canadian.dto.CnfFoodResponse;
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
 * Mapper from CNF FoodResponse DTO to domain Food model.
 * Story 1.5: CNF & CoFID Adapters - AC#1, AC#3
 */
@Component
public class CnfFoodMapper {

    private static final Logger logger = LoggerFactory.getLogger(CnfFoodMapper.class);
    private final NutrientRepository nutrientRepository;
    private final CnfNutrientMapper nutrientMapper;

    public CnfFoodMapper(NutrientRepository nutrientRepository, CnfNutrientMapper nutrientMapper) {
        this.nutrientRepository = nutrientRepository;
        this.nutrientMapper = nutrientMapper;
    }

    /**
     * Convert CNF FoodResponse DTO to domain Food model.
     */
    public Food toDomainFood(CnfFoodResponse cnfFood) {
        if (cnfFood == null || cnfFood.getFoodName() == null) {
            return null;
        }

        Food food = new Food();
        food.setName(cnfFood.getFoodName());
        food.setSource("CNF");
        food.setExtractionDate(LocalDateTime.now());

        // Store CNF food code in metadata
        java.util.Map<String, Object> metadata = new java.util.HashMap<>();
        metadata.put("cnfCode", cnfFood.getFoodCode());
        metadata.put("source", "CNF");
        food.setMetadata(metadata);

        // Map nutrients (Energy, macros, micros)
        List<FoodNutrient> nutrients = mapNutrients(cnfFood);
        food.setNutrients(nutrients);

        logger.debug("Mapped CNF food '{}': {} nutrients", food.getName(), nutrients.size());
        return food;
    }

    /**
     * Map CNF nutrient values to domain FoodNutrient objects.
     */
    private List<FoodNutrient> mapNutrients(CnfFoodResponse cnfFood) {
        List<FoodNutrient> nutrients = new ArrayList<>();

        // Energy (kCal) - CNF primary source
        if (cnfFood.getEnergyKcal() != null && cnfFood.getEnergyKcal() > 0) {
            Optional<Nutrient> energyNutrient = nutrientRepository.findByInfoodsCode("ENERC_KCAL");
            if (energyNutrient.isPresent()) {
                FoodNutrient fn = new FoodNutrient();
                fn.setNutrient(energyNutrient.get());
                fn.setValue(cnfFood.getEnergyKcal());
                fn.setSource("CNF");
                fn.setConfidence(1.0);
                nutrients.add(fn);
            }
        }

        // Protein
        if (cnfFood.getProtein() != null) {
            FoodNutrient fn = createFoodNutrient("PROT", cnfFood.getProtein());
            if (fn != null) nutrients.add(fn);
        }

        // Fat
        if (cnfFood.getFat() != null) {
            FoodNutrient fn = createFoodNutrient("FAT", cnfFood.getFat());
            if (fn != null) nutrients.add(fn);
        }

        // Carbohydrate
        if (cnfFood.getCarbohydrate() != null) {
            FoodNutrient fn = createFoodNutrient("CHOCDF", cnfFood.getCarbohydrate());
            if (fn != null) nutrients.add(fn);
        }

        // Fiber
        if (cnfFood.getFiber() != null) {
            FoodNutrient fn = createFoodNutrient("FIBTG", cnfFood.getFiber());
            if (fn != null) nutrients.add(fn);
        }

        // Micronutrients
        if (cnfFood.getVitaminA() != null) {
            FoodNutrient fn = createFoodNutrient("VITA_RAE", cnfFood.getVitaminA());
            if (fn != null) nutrients.add(fn);
        }
        if (cnfFood.getVitaminC() != null) {
            FoodNutrient fn = createFoodNutrient("VITC", cnfFood.getVitaminC());
            if (fn != null) nutrients.add(fn);
        }
        if (cnfFood.getVitaminD() != null) {
            FoodNutrient fn = createFoodNutrient("VITD", cnfFood.getVitaminD());
            if (fn != null) nutrients.add(fn);
        }
        if (cnfFood.getIron() != null) {
            FoodNutrient fn = createFoodNutrient("FE", cnfFood.getIron());
            if (fn != null) nutrients.add(fn);
        }
        if (cnfFood.getCalcium() != null) {
            FoodNutrient fn = createFoodNutrient("CA", cnfFood.getCalcium());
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
            fn.setSource("CNF");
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
