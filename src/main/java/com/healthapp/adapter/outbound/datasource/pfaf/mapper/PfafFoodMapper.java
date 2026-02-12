package com.healthapp.adapter.outbound.datasource.pfaf.mapper;

import com.healthapp.adapter.outbound.datasource.pfaf.dto.PfafPlantResponse;
import com.healthapp.domain.model.Food;
import com.healthapp.domain.model.FoodPhytochemical;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mapper from PFAF PlantResponse DTO to domain Food model.
 * Story 1.6: PFAF Source Adapter
 */
@Component
public class PfafFoodMapper {

    private static final Logger logger = LoggerFactory.getLogger(PfafFoodMapper.class);

    private final PfafPhytochemicalMapper phytochemicalMapper;

    public PfafFoodMapper(PfafPhytochemicalMapper phytochemicalMapper) {
        this.phytochemicalMapper = phytochemicalMapper;
    }

    /**
     * Convert PFAF PlantResponse DTO to domain Food model.
     * Maps botanical metadata and extracts phytochemicals.
     *
     * @param plant PFAF plant DTO from API
     * @return domain Food model
     */
    public Food toDomainFood(PfafPlantResponse plant) {
        if (plant == null) {
            return null;
        }

        Food food = new Food();

        // Basic food properties - combine scientific and common names
        String displayName = buildPlantName(plant.getCommonName(), plant.getScientificName());
        food.setName(displayName);
        food.setSource("PFAF");
        food.setExtractionDate(LocalDateTime.now());

        // Botanical metadata in JSONB
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("scientific_name", plant.getScientificName());
        metadata.put("common_name", plant.getCommonName());
        metadata.put("traditional_uses", plant.getTraditionalUses());
        metadata.put("medicinal_properties", plant.getMedicinalProperties());
        metadata.put("pfaf_id", plant.getId());
        if (plant.getDescription() != null) {
            metadata.put("description", plant.getDescription());
        }
        food.setMetadata(metadata);

        // Extract phytochemicals from PFAF data
        List<FoodPhytochemical> phytos = phytochemicalMapper.extractPhytochemicals(
            plant.getPhytochemicals(),
            "PFAF",
            food.getExtractionDate()
        );
        food.setPhytochemicals(phytos);

        // PFAF doesn't provide nutrition data (not a nutrition database)
        food.setNutrients(new ArrayList<>());

        return food;
    }

    /**
     * Validate if a plant has required data for acceptance.
     * AC#3: Must have botanical names and minimum 3 phytochemicals.
     *
     * @param plant PFAF plant response
     * @return true if plant meets validation criteria
     */
    public boolean isValid(PfafPlantResponse plant) {
        if (plant == null) {
            return false;
        }

        // AC#3: Must have scientific name and common name
        if (plant.getScientificName() == null || plant.getScientificName().isEmpty() ||
            plant.getCommonName() == null || plant.getCommonName().isEmpty()) {
            return false;
        }

        // AC#3: Must have at least 3 phytochemicals
        if (plant.getPhytochemicals() == null || plant.getPhytochemicals().size() < 3) {
            return false;
        }

        return true;
    }

    /**
     * Build a display name from common and scientific names.
     */
    private String buildPlantName(String commonName, String scientificName) {
        if (commonName != null && !commonName.isEmpty() &&
            scientificName != null && !scientificName.isEmpty()) {
            return commonName + " (" + scientificName + ")";
        } else if (commonName != null && !commonName.isEmpty()) {
            return commonName;
        } else if (scientificName != null && !scientificName.isEmpty()) {
            return scientificName;
        } else {
            return "Unknown Plant";
        }
    }
}
