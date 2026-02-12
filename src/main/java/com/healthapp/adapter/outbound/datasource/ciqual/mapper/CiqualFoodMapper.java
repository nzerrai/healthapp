package com.healthapp.adapter.outbound.datasource.ciqual.mapper;

import com.healthapp.adapter.outbound.datasource.ciqual.dto.CiqualFoodRow;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.model.FoodNutrient;
import com.healthapp.domain.model.Nutrient;
import com.healthapp.domain.port.outbound.NutrientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mapper from Ciqual DTO to Domain Food model.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 * AC#2: Normalisation et Mapping des Nutriments Ciqual
 * AC#3: Persistence dans `foods` et `food_nutrients`
 */
@Component
public class CiqualFoodMapper {

    private static final Logger logger = LoggerFactory.getLogger(CiqualFoodMapper.class);

    private final NutrientRepository nutrientRepository;

    // Mapping Ciqual column names → INFOODS codes
    // This matches the nutrient reference data in V6__insert_ciqual_nutrient_mapping.sql
    private static final Map<String, String> CIQUAL_TO_INFOODS = Map.ofEntries(
        // Macronutrients
        Map.entry("Protéines (g)", "PROT"),
        Map.entry("Glucides (g)", "CHOAVL"),
        Map.entry("Lipides (g)", "FAT"),
        Map.entry("Fibres alimentaires (g)", "FIBTG"),
        Map.entry("Energie (kcal)", "ENERC"),
        Map.entry("Energie (kJ)", "ENERKJ"),
        Map.entry("Eau (g)", "WATER"),
        Map.entry("Alcool (g)", "ALC"),

        // Carbohydrates
        Map.entry("Sucres (g)", "SUGAR"),
        Map.entry("Amidon (g)", "STARCH"),

        // Lipids
        Map.entry("AG saturés (g)", "FASAT"),
        Map.entry("AG monoinsaturés (g)", "FAMS"),
        Map.entry("AG polyinsaturés (g)", "FAPU"),
        Map.entry("Cholestérol (mg)", "CHOLE"),

        // Vitamins - Fat-soluble
        Map.entry("Vitamine A (µg)", "VITA"),
        Map.entry("Beta-Carotène (µg)", "CARTB"),
        Map.entry("Vitamine D (µg)", "VITD"),
        Map.entry("Vitamine E (mg)", "VITE"),

        // Vitamins - Water-soluble
        Map.entry("Vitamine C (mg)", "VITC"),
        Map.entry("Vitamine B1 (mg)", "THIA"),
        Map.entry("Vitamine B2 (mg)", "RIBF"),
        Map.entry("Vitamine B3 (mg)", "NIA"),
        Map.entry("Vitamine B5 (mg)", "PANTAC"),
        Map.entry("Vitamine B6 (mg)", "VITB6"),
        Map.entry("Vitamine B9 (µg)", "FOL"),
        Map.entry("Vitamine B12 (µg)", "VITB12"),

        // Minerals
        Map.entry("Calcium (mg)", "CA"),
        Map.entry("Magnésium (mg)", "MG"),
        Map.entry("Phosphore (mg)", "P"),
        Map.entry("Potassium (mg)", "K"),
        Map.entry("Sodium (mg)", "NA"),
        Map.entry("Fer (mg)", "FE"),
        Map.entry("Zinc (mg)", "ZN"),
        Map.entry("Cuivre (mg)", "CU"),
        Map.entry("Sélénium (µg)", "SE"),
        Map.entry("Iode (µg)", "ID"),
        Map.entry("Manganèse (mg)", "MN")
    );

    public CiqualFoodMapper(NutrientRepository nutrientRepository) {
        this.nutrientRepository = nutrientRepository;
    }

    /**
     * Convert Ciqual DTO to domain Food model.
     * AC#2: Maps Ciqual nutrient codes to unified taxonomy.
     * AC#3: Prepares data for persistence in `foods` and `food_nutrients`.
     */
    public Food toDomainFood(CiqualFoodRow row) {
        if (row == null) {
            return null;
        }

        Food food = new Food();
        food.setName(row.getFoodName());
        food.setSource("CIQUAL");
        food.setExtractionDate(LocalDateTime.now());

        // Metadata JSONB
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("ciqual_code", row.getCiqualCode());
        metadata.put("ciqual_group", row.getFoodGroup());
        metadata.put("version", "2025");
        food.setMetadata(metadata);

        // Map nutrients
        List<FoodNutrient> foodNutrients = mapNutrients(row.getNutrientValues());
        food.setNutrients(foodNutrients);

        return food;
    }

    /**
     * Map Ciqual nutrient values to domain FoodNutrient objects.
     * AC#2: Minimum 95% of records must have at least one nutrient mapped.
     */
    private List<FoodNutrient> mapNutrients(Map<String, Double> ciqualNutrients) {
        List<FoodNutrient> result = new ArrayList<>();

        if (ciqualNutrients == null || ciqualNutrients.isEmpty()) {
            return result;
        }

        int mappedCount = 0;
        int unmappedCount = 0;

        for (Map.Entry<String, Double> entry : ciqualNutrients.entrySet()) {
            String ciqualColumnName = entry.getKey(); // e.g., "Protéines (g)"
            Double value = entry.getValue();

            if (value == null) {
                continue; // Skip missing values
            }

            // Find INFOODS code
            String infoodsCode = CIQUAL_TO_INFOODS.get(ciqualColumnName);
            if (infoodsCode == null) {
                unmappedCount++;
                continue; // Skip unmapped nutrients
            }

            // Find nutrient in database
            Nutrient nutrient = nutrientRepository.findByInfoodsCode(infoodsCode).orElse(null);
            if (nutrient == null) {
                logger.warn("Nutrient not found in DB for INFOODS code: {}", infoodsCode);
                unmappedCount++;
                continue;
            }

            // Create FoodNutrient
            FoodNutrient foodNutrient = new FoodNutrient();
            foodNutrient.setNutrient(nutrient);
            foodNutrient.setValue(value);
            foodNutrient.setSource("CIQUAL");
            foodNutrient.setConfidence(1.0); // Official data

            result.add(foodNutrient);
            mappedCount++;
        }

        if (mappedCount == 0 && unmappedCount > 0) {
            logger.warn("No nutrients mapped for this food (all {} nutrients unmapped)", unmappedCount);
        }

        return result;
    }
}
