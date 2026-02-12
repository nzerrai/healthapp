package com.healthapp.adapter.outbound.datasource.canadian.mapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

/**
 * Maps CNF nutrient codes to INFOODS codes.
 * Loads mapping from cnf-nutrient-mapping.csv.
 * Story 1.5: CNF & CoFID Adapters - AC#1
 */
@Component
public class CnfNutrientMapper {

    private static final Logger logger = LoggerFactory.getLogger(CnfNutrientMapper.class);

    private final Map<String, String> cnfToInfoodsMap = new HashMap<>();
    private final Map<String, String> cnfNameMap = new HashMap<>();

    public CnfNutrientMapper() {
        loadMappings();
    }

    /**
     * Load CNF nutrient mappings from CSV file.
     */
    private void loadMappings() {
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(
                getClass().getClassLoader().getResourceAsStream("cnf-nutrient-mapping.csv")
            )
        )) {
            String line;
            int count = 0;
            boolean isHeader = true;

            while ((line = reader.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;  // Skip header
                }

                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    String cnfCode = parts[0].trim();
                    String cnfName = parts[1].trim();
                    String infoodsCode = parts[2].trim();

                    cnfToInfoodsMap.put(cnfCode, infoodsCode);
                    cnfNameMap.put(cnfName.toLowerCase(), infoodsCode);
                    count++;
                }
            }

            logger.info("Loaded {} CNF nutrient mappings from CSV", count);

        } catch (Exception e) {
            logger.error("Failed to load CNF nutrient mappings", e);
        }
    }

    /**
     * Get INFOODS code for a CNF nutrient code.
     * Maps Canadian Nutrient File nutrient codes to unified INFOODS taxonomy codes.
     *
     * @param cnfCode CNF nutrient code (e.g., "111" for energy kcal, "200" for protein)
     * @return INFOODS code (e.g., "ENERC_KCAL", "PROT"), or null if code not found
     * @see <a href="https://www.canada.ca/en/health-canada/services/food-nutrition/food-labelling/nutrient-composition/canadian-nutrient-file.html">CNF Documentation</a>
     */
    public String getInfoodsCode(String cnfCode) {
        return cnfToInfoodsMap.getOrDefault(cnfCode, null);
    }

    /**
     * Get INFOODS code for a CNF nutrient name.
     * Performs case-insensitive lookup of nutrient names to INFOODS codes.
     * Useful when CNF data contains human-readable names instead of numeric codes.
     *
     * @param cnfName CNF nutrient name (e.g., "Protein", "Energy (kcal)")
     * @return INFOODS code, or null if name not found
     */
    public String getInfoodsCodeByName(String cnfName) {
        return cnfNameMap.getOrDefault(cnfName.toLowerCase(), null);
    }

    /**
     * Get total number of loaded nutrient code mappings.
     * CNF typically has 35+ distinct nutrient codes (energy, macros, vitamins, minerals).
     *
     * @return Count of mappings loaded from cnf-nutrient-mapping.csv
     */
    public int getMappingCount() {
        return cnfToInfoodsMap.size();
    }

    /**
     * Check if a CNF nutrient code is mappable to INFOODS.
     * Used for validation during CSV parsing to detect unknown nutrient codes.
     *
     * @param cnfCode CNF nutrient code to check
     * @return true if code exists in mapping, false otherwise
     */
    public boolean isMappable(String cnfCode) {
        return cnfToInfoodsMap.containsKey(cnfCode);
    }
}
