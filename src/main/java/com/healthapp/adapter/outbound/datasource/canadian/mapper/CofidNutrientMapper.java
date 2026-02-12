package com.healthapp.adapter.outbound.datasource.canadian.mapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Mapper for CoFID (UK) nutrient codes to INFOODS standard codes.
 * Story 1.5: CNF & CoFID Adapters - AC#1
 *
 * CoFID uses UK-specific nutrient identifiers that differ from USDA and CNF.
 * This mapper converts UK codes to standardized INFOODS codes for database storage.
 *
 * Special handling for CoFID data quality flags:
 * - "N" = nutrient not present in food
 * - "*" = insufficient data or estimate only
 * - "N/A" = not analyzed
 * All wildcard values are treated as missing/null.
 */
@Component
public class CofidNutrientMapper {

    private static final Logger logger = LoggerFactory.getLogger(CofidNutrientMapper.class);

    // UK CoFID code → INFOODS code mapping
    private static final Map<String, String> UK_TO_INFOODS_MAPPING = new HashMap<>();

    static {
        // Energy
        UK_TO_INFOODS_MAPPING.put("ENERC", "ENERC_KCAL");          // Energy (kcal)
        UK_TO_INFOODS_MAPPING.put("ENERKJ", "ENERC_KJ");            // Energy (kJ)

        // Macronutrients
        UK_TO_INFOODS_MAPPING.put("PROT", "PROT");                  // Protein
        UK_TO_INFOODS_MAPPING.put("FAT", "FAT");                    // Total fat
        UK_TO_INFOODS_MAPPING.put("FASM", "FATSM");                 // Saturated fat
        UK_TO_INFOODS_MAPPING.put("CHOAVLDF", "CHOCDF");            // Carbohydrate
        UK_TO_INFOODS_MAPPING.put("FIBTG", "FIBTG");                // Total fiber
        UK_TO_INFOODS_MAPPING.put("SUGAR", "SUGAR");                // Total sugars

        // Micronutrients
        UK_TO_INFOODS_MAPPING.put("VITA_RAE", "VITA_RAE");          // Vitamin A (μg RAE)
        UK_TO_INFOODS_MAPPING.put("VITC", "VITC");                  // Vitamin C (mg)
        UK_TO_INFOODS_MAPPING.put("VITD", "VITD");                  // Vitamin D (μg)
        UK_TO_INFOODS_MAPPING.put("FE", "FE");                      // Iron (mg)
        UK_TO_INFOODS_MAPPING.put("CA", "CA");                      // Calcium (mg)
        UK_TO_INFOODS_MAPPING.put("NA", "NA");                      // Sodium (mg)
    }

    /**
     * Convert UK CoFID nutrient code to INFOODS standard code.
     *
     * @param ukCode UK nutrient code (e.g., "PROT", "VITA_RAE")
     * @return INFOODS code, or original code if no mapping found
     */
    public String mapToInfoodsCode(String ukCode) {
        if (ukCode == null || ukCode.trim().isEmpty()) {
            return null;
        }

        String normalized = ukCode.trim().toUpperCase();
        String infoodsCode = UK_TO_INFOODS_MAPPING.getOrDefault(normalized, normalized);

        if (!infoodsCode.equals(normalized)) {
            logger.debug("Mapped UK code {} → INFOODS code {}", normalized, infoodsCode);
        }

        return infoodsCode;
    }

    /**
     * Check if a value is a CoFID wildcard/special value indicating missing data.
     *
     * CoFID special values:
     * - "N" = nutrient not present
     * - "*" = insufficient data
     * - "N/A" = not analyzed
     * - Empty string = missing
     *
     * @param value Raw value from CSV
     * @return true if value is wildcard/missing, false if valid numeric data
     */
    public boolean isWildcardValue(String value) {
        if (value == null || value.trim().isEmpty()) {
            return true;
        }

        String normalized = value.trim().toUpperCase();
        return normalized.equals("N") || normalized.equals("*") || normalized.equals("N/A");
    }

    /**
     * Safely parse a numeric value, handling CoFID wildcards.
     *
     * @param value Raw value from CSV
     * @return Parsed Double value, or null if wildcard/invalid
     */
    public Double parseNumericValue(String value) {
        if (isWildcardValue(value)) {
            return null;
        }

        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            logger.debug("Failed to parse numeric value '{}' as Double", value);
            return null;
        }
    }

    /**
     * Validate CoFID data quality indicator.
     *
     * @param dataQuality Quality flag from CoFID ("A", "B", "C", etc.)
     * @return true if quality is "A" or "B" (good quality), false otherwise
     */
    public boolean isGoodDataQuality(String dataQuality) {
        if (dataQuality == null) {
            return false;
        }

        String normalized = dataQuality.trim().toUpperCase();
        return normalized.equals("A") || normalized.equals("B");
    }

    /**
     * Get all mapped UK→INFOODS codes.
     *
     * @return Immutable copy of mapping table
     */
    public Map<String, String> getMappingTable() {
        return new HashMap<>(UK_TO_INFOODS_MAPPING);
    }
}
