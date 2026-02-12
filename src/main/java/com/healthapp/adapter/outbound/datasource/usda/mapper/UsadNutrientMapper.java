package com.healthapp.adapter.outbound.datasource.usda.mapper;

import com.healthapp.adapter.outbound.datasource.usda.dto.UsadFoodNutrientResponse;
import com.healthapp.adapter.outbound.datasource.usda.dto.UsadNutrientResponse;
import com.healthapp.domain.model.FoodNutrient;
import com.healthapp.domain.model.Nutrient;
import com.healthapp.domain.port.outbound.NutrientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Mapper for USDA nutrient IDs to INFOODS codes and domain Nutrient models.
 * Loads mapping from CSV file: data/usda-nutrient-mapping.csv
 * Story 1.4: USDA FoodData Central Source Adapter - AC#1
 */
@Component
public class UsadNutrientMapper {

    private static final Logger logger = LoggerFactory.getLogger(UsadNutrientMapper.class);

    private final NutrientRepository nutrientRepository;
    private final Map<Integer, NutrientMapping> usdaToInfoodsMap = new HashMap<>();

    public UsadNutrientMapper(NutrientRepository nutrientRepository) {
        this.nutrientRepository = nutrientRepository;
        loadNutrientMappings();
    }

    /**
     * Load USDA → INFOODS mappings from CSV file.
     */
    private void loadNutrientMappings() {
        try {
            ClassPathResource resource = new ClassPathResource("data/usda-nutrient-mapping.csv");
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
                String line;
                int lineNumber = 0;

                while ((line = reader.readLine()) != null) {
                    lineNumber++;
                    line = line.trim();

                    // Skip comments and empty lines
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }

                    // Parse CSV line: usda_id,usda_name,infoods_code,unit,conversion_factor,notes
                    String[] parts = line.split(",", -1); // -1 to keep trailing empty strings
                    if (parts.length < 5) {
                        logger.warn("Skipping invalid CSV line {} (expected 6 columns): {}", lineNumber, line);
                        continue;
                    }

                    try {
                        Integer usdaId = Integer.parseInt(parts[0].trim());
                        String usdaName = parts[1].trim();
                        String infoodsCode = parts[2].trim();
                        String unit = parts[3].trim();
                        Double conversionFactor = Double.parseDouble(parts[4].trim());
                        String notes = parts.length > 5 ? parts[5].trim() : "";

                        NutrientMapping mapping = new NutrientMapping(
                            usdaId, usdaName, infoodsCode, unit, conversionFactor, notes
                        );
                        usdaToInfoodsMap.put(usdaId, mapping);

                    } catch (NumberFormatException e) {
                        logger.warn("Skipping CSV line {} with invalid number format: {}", lineNumber, line);
                    }
                }

                logger.info("Loaded {} USDA nutrient mappings from CSV", usdaToInfoodsMap.size());

            }
        } catch (IOException e) {
            logger.error("Failed to load USDA nutrient mappings from CSV: {}", e.getMessage());
            throw new RuntimeException("Failed to load USDA nutrient mappings", e);
        }
    }

    /**
     * Map USDA FoodNutrientResponse to domain FoodNutrient.
     * Converts USDA nutrient ID to INFOODS code and handles unit conversions.
     *
     * @param usdaFoodNutrient USDA food nutrient DTO
     * @param source data source (e.g., "USDA")
     * @return domain FoodNutrient or null if nutrient not mappable
     */
    public FoodNutrient toDomainFoodNutrient(UsadFoodNutrientResponse usdaFoodNutrient, String source) {
        if (usdaFoodNutrient == null || usdaFoodNutrient.getNutrient() == null) {
            return null;
        }

        UsadNutrientResponse usdaNutrient = usdaFoodNutrient.getNutrient();
        Integer usdaId = usdaNutrient.getId();

        // Check if we have a mapping for this USDA nutrient ID
        NutrientMapping mapping = usdaToInfoodsMap.get(usdaId);
        if (mapping == null) {
            logger.debug("No INFOODS mapping for USDA nutrient ID {}: {}", usdaId, usdaNutrient.getName());
            return null; // Skip unmapped nutrients
        }

        // Get or create Nutrient entity
        Nutrient nutrient = getOrCreateNutrient(mapping);

        // Get nutrient value and apply conversion factor
        Double rawAmount = usdaFoodNutrient.getAmount();
        if (rawAmount == null) {
            return null; // No value available
        }

        Double convertedAmount = rawAmount * mapping.conversionFactor;

        // Create FoodNutrient
        FoodNutrient foodNutrient = new FoodNutrient();
        foodNutrient.setNutrient(nutrient);
        foodNutrient.setValue(convertedAmount);
        foodNutrient.setSource(source);
        foodNutrient.setConfidence(1.0); // USDA official data = high confidence

        return foodNutrient;
    }

    /**
     * Get existing Nutrient from repository or create new one.
     */
    private Nutrient getOrCreateNutrient(NutrientMapping mapping) {
        // Try to find existing nutrient by INFOODS code
        Optional<Nutrient> existing = nutrientRepository.findByInfoodsCode(mapping.infoodsCode);

        if (existing.isPresent()) {
            return existing.get();
        }

        // Create new nutrient
        Nutrient nutrient = new Nutrient();
        nutrient.setInfoodsCode(mapping.infoodsCode);
        nutrient.setName(mapping.usdaName);
        nutrient.setUnit(mapping.unit);

        // Save to repository
        return nutrientRepository.save(nutrient);
    }

    /**
     * Get INFOODS code for a USDA nutrient ID.
     */
    public String getInfoodsCode(Integer usdaId) {
        NutrientMapping mapping = usdaToInfoodsMap.get(usdaId);
        return mapping != null ? mapping.infoodsCode : null;
    }

    /**
     * Check if a USDA nutrient ID is mappable.
     */
    public boolean isMappable(Integer usdaId) {
        return usdaToInfoodsMap.containsKey(usdaId);
    }

    /**
     * Get total number of loaded mappings.
     */
    public int getMappingCount() {
        return usdaToInfoodsMap.size();
    }

    /**
     * Internal class to hold nutrient mapping data.
     */
    private static class NutrientMapping {
        final Integer usdaId;
        final String usdaName;
        final String infoodsCode;
        final String unit;
        final Double conversionFactor;
        final String notes;

        NutrientMapping(Integer usdaId, String usdaName, String infoodsCode, String unit, Double conversionFactor, String notes) {
            this.usdaId = usdaId;
            this.usdaName = usdaName;
            this.infoodsCode = infoodsCode;
            this.unit = unit;
            this.conversionFactor = conversionFactor;
            this.notes = notes;
        }
    }
}
