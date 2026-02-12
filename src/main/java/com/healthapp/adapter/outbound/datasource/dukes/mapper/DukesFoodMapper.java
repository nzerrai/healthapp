package com.healthapp.adapter.outbound.datasource.dukes.mapper;

import com.healthapp.adapter.outbound.datasource.dukes.dto.DukesCompoundResponse;
import com.healthapp.adapter.outbound.datasource.dukes.dto.PlantAssociation;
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
 * Mapper from Duke's CompoundResponse DTO to domain Food model.
 * Creates Food records by grouping compounds per plant (reverse mapping).
 * Story 1.6: Duke's Source Adapter
 */
@Component
public class DukesFoodMapper {

    private static final Logger logger = LoggerFactory.getLogger(DukesFoodMapper.class);

    private final DukesPhytochemicalMapper phytochemicalMapper;

    public DukesFoodMapper(DukesPhytochemicalMapper phytochemicalMapper) {
        this.phytochemicalMapper = phytochemicalMapper;
    }

    /**
     * Convert list of Duke's compounds to domain Food models.
     * Groups compounds by plant to create one Food per plant.
     * This is reverse mapping: compounds → plants.
     *
     * @param compounds Duke's compounds from API
     * @return list of Food models, one per plant
     */
    public List<Food> toDomainFoods(List<DukesCompoundResponse> compounds) {
        if (compounds == null || compounds.isEmpty()) {
            return new ArrayList<>();
        }

        // Group compounds by plant
        Map<String, Food> plantFoods = new HashMap<>();

        for (DukesCompoundResponse compound : compounds) {
            if (compound.getPlants() == null || compound.getPlants().isEmpty()) {
                continue; // Skip compounds with no plant associations
            }

            // Create or update Food for each plant containing this compound
            for (PlantAssociation plant : compound.getPlants()) {
                String scientificName = plant.getScientificName();

                if (scientificName == null || scientificName.isEmpty()) {
                    logger.warn("Skipping plant association without scientific name for compound '{}'",
                        compound.getCompoundName());
                    continue;
                }

                // Get or create Food for this plant
                Food food = plantFoods.computeIfAbsent(scientificName, key -> {
                    Food f = new Food();
                    f.setName(buildPlantName(plant.getCommonName(), plant.getScientificName()));
                    f.setSource("DUKE");
                    f.setExtractionDate(LocalDateTime.now());
                    f.setNutrients(new ArrayList<>());
                    f.setPhytochemicals(new ArrayList<>());

                    // Store plant metadata
                    Map<String, Object> metadata = new HashMap<>();
                    metadata.put("scientific_name", scientificName);
                    if (plant.getCommonName() != null) {
                        metadata.put("common_name", plant.getCommonName());
                    }
                    f.setMetadata(metadata);

                    return f;
                });

                // Add this compound to the plant's phytochemicals
                FoodPhytochemical phyto = phytochemicalMapper.extractPhytochemical(
                    compound,
                    "DUKE",
                    plant.getConcentration(),
                    plant.getUnit(),
                    food.getExtractionDate()
                );

                if (phyto != null) {
                    food.getPhytochemicals().add(phyto);
                }
            }
        }

        return new ArrayList<>(plantFoods.values());
    }

    /**
     * Validate if a plant has required data for acceptance.
     * AC#3: Must have scientific name and minimum 3 phytochemicals.
     *
     * @param food Food model to validate
     * @return true if food meets validation criteria
     */
    public boolean isValid(Food food) {
        if (food == null || food.getMetadata() == null) {
            return false;
        }

        // AC#3: Must have scientific name
        String scientificName = (String) food.getMetadata().get("scientific_name");
        if (scientificName == null || scientificName.isEmpty()) {
            return false;
        }

        // AC#3: Must have at least 3 phytochemicals
        if (food.getPhytochemicals() == null || food.getPhytochemicals().size() < 3) {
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
