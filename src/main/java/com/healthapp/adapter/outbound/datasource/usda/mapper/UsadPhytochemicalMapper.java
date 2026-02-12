package com.healthapp.adapter.outbound.datasource.usda.mapper;

import com.healthapp.adapter.outbound.datasource.usda.dto.UsadFoodComponentResponse;
import com.healthapp.domain.model.FoodPhytochemical;
import com.healthapp.domain.model.Phytochemical;
import com.healthapp.domain.port.outbound.PhytochemicalRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Mapper for extracting phytochemicals from USDA food components.
 * Story 1.4: USDA FoodData Central Source Adapter - AC#3 Phytochemical extraction
 */
@Component
public class UsadPhytochemicalMapper {

    private static final Logger logger = LoggerFactory.getLogger(UsadPhytochemicalMapper.class);

    private final PhytochemicalRepository phytochemicalRepository;

    // Patterns to identify phytochemical components
    private static final List<Pattern> PHYTOCHEMICAL_PATTERNS = List.of(
        Pattern.compile(".*carotene.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile(".*lycopene.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile(".*lutein.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile(".*zeaxanthin.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile(".*cryptoxanthin.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile(".*quercetin.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile(".*kaempferol.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile(".*myricetin.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile(".*anthocyanidin.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile(".*flavonoid.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile(".*polyphenol.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile(".*isoflavone.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile(".*resveratrol.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile(".*catechin.*", Pattern.CASE_INSENSITIVE),
        Pattern.compile(".*proanthocyanidin.*", Pattern.CASE_INSENSITIVE)
    );

    public UsadPhytochemicalMapper(PhytochemicalRepository phytochemicalRepository) {
        this.phytochemicalRepository = phytochemicalRepository;
    }

    /**
     * Extract phytochemicals from USDA food components.
     *
     * @param foodComponents list of food component DTOs
     * @param source data source (e.g., "USDA")
     * @param extractionDate extraction date
     * @return list of FoodPhytochemical domain objects
     */
    public List<FoodPhytochemical> extractPhytochemicals(
            List<UsadFoodComponentResponse> foodComponents,
            String source,
            LocalDateTime extractionDate) {

        List<FoodPhytochemical> phytochemicals = new ArrayList<>();

        if (foodComponents == null || foodComponents.isEmpty()) {
            return phytochemicals;
        }

        for (UsadFoodComponentResponse component : foodComponents) {
            if (isPhytochemical(component)) {
                FoodPhytochemical foodPhyto = mapToFoodPhytochemical(component, source, extractionDate);
                if (foodPhyto != null) {
                    phytochemicals.add(foodPhyto);
                }
            }
        }

        logger.debug("Extracted {} phytochemicals from {} food components",
            phytochemicals.size(), foodComponents.size());

        return phytochemicals;
    }

    /**
     * Check if a food component is a phytochemical based on name patterns.
     */
    private boolean isPhytochemical(UsadFoodComponentResponse component) {
        if (component == null || component.getName() == null) {
            return false;
        }

        // Skip refuse/waste components
        if (Boolean.TRUE.equals(component.getIsRefuse())) {
            return false;
        }

        String name = component.getName();

        // Check if name matches any phytochemical pattern
        for (Pattern pattern : PHYTOCHEMICAL_PATTERNS) {
            if (pattern.matcher(name).matches()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Map USDA food component to FoodPhytochemical domain object.
     */
    private FoodPhytochemical mapToFoodPhytochemical(
            UsadFoodComponentResponse component,
            String source,
            LocalDateTime extractionDate) {

        String componentName = component.getName();

        // Get or create Phytochemical entity
        Phytochemical phyto = getOrCreatePhytochemical(componentName);

        // Extract amount and unit
        // USDA provides pctWeight (percentage) or gramWeight (grams)
        Double amount = null;
        String unit = null;

        if (component.getGramWeight() != null && component.getGramWeight() > 0) {
            amount = component.getGramWeight();
            unit = "g";
        } else if (component.getPctWeight() != null && component.getPctWeight() > 0) {
            amount = component.getPctWeight();
            unit = "%";
        }

        if (amount == null) {
            logger.debug("Skipping phytochemical '{}' - no amount data", componentName);
            return null;
        }

        // Create FoodPhytochemical
        FoodPhytochemical foodPhyto = new FoodPhytochemical();
        foodPhyto.setPhytochemical(phyto);
        foodPhyto.setAmount(amount);
        foodPhyto.setUnit(unit);
        foodPhyto.setSource(source);
        foodPhyto.setExtractionDate(extractionDate);

        return foodPhyto;
    }

    /**
     * Get existing Phytochemical from repository or create new one.
     */
    private Phytochemical getOrCreatePhytochemical(String name) {
        // Generate code from name (uppercase, spaces to underscores, max 50 chars)
        String code = generateCode(name);

        // Try to find existing phytochemical by code or name
        Optional<Phytochemical> existing = phytochemicalRepository.findByCode(code);
        if (existing.isEmpty()) {
            existing = phytochemicalRepository.findByName(name);
        }

        if (existing.isPresent()) {
            return existing.get();
        }

        // Create new phytochemical
        Phytochemical phyto = new Phytochemical();
        phyto.setCode(code);
        phyto.setName(name);
        phyto.setDescription("Extracted from USDA FoodData Central food components");

        // Save to repository
        return phytochemicalRepository.save(phyto);
    }

    /**
     * Generate a code from phytochemical name.
     * Example: "Beta-carotene" → "BETA_CAROTENE"
     */
    private String generateCode(String name) {
        if (name == null) {
            return "UNKNOWN";
        }

        String code = name.toUpperCase()
            .replaceAll("[^A-Z0-9]+", "_")  // Replace non-alphanumeric with underscore
            .replaceAll("^_+|_+$", "");      // Trim leading/trailing underscores

        // Truncate to 50 characters
        if (code.length() > 50) {
            code = code.substring(0, 50);
        }

        return code;
    }
}
