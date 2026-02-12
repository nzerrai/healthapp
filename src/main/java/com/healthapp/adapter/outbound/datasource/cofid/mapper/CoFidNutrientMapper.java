package com.healthapp.adapter.outbound.datasource.cofid.mapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

/**
 * Maps CoFID nutrient codes to INFOODS codes.
 * Loads mapping from cofid-nutrient-mapping.csv.
 * Story 1.5: CNF & CoFID Adapters - AC#1
 */
@Component
public class CoFidNutrientMapper {

    private static final Logger logger = LoggerFactory.getLogger(CoFidNutrientMapper.class);

    private final Map<String, String> cofidToInfoodsMap = new HashMap<>();
    private final Map<String, String> cofidNameMap = new HashMap<>();

    public CoFidNutrientMapper() {
        loadMappings();
    }

    /**
     * Load CoFID nutrient mappings from CSV file.
     */
    private void loadMappings() {
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(
                getClass().getClassLoader().getResourceAsStream("cofid-nutrient-mapping.csv")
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
                    String cofidCode = parts[0].trim();
                    String cofidName = parts[1].trim();
                    String infoodsCode = parts[2].trim();

                    cofidToInfoodsMap.put(cofidCode, infoodsCode);
                    cofidNameMap.put(cofidName.toLowerCase(), infoodsCode);
                    count++;
                }
            }

            logger.info("Loaded {} CoFID nutrient mappings from CSV", count);

        } catch (Exception e) {
            logger.error("Failed to load CoFID nutrient mappings", e);
        }
    }

    /**
     * Get INFOODS code for a CoFID nutrient code.
     */
    public String getInfoodsCode(String cofidCode) {
        return cofidToInfoodsMap.getOrDefault(cofidCode, null);
    }

    /**
     * Get INFOODS code for a CoFID nutrient name.
     */
    public String getInfoodsCodeByName(String cofidName) {
        return cofidNameMap.getOrDefault(cofidName.toLowerCase(), null);
    }

    /**
     * Get total number of loaded mappings.
     */
    public int getMappingCount() {
        return cofidToInfoodsMap.size();
    }

    /**
     * Check if CoFID code is mappable.
     */
    public boolean isMappable(String cofidCode) {
        return cofidToInfoodsMap.containsKey(cofidCode);
    }
}
