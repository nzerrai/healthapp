package com.healthapp.adapter.outbound.datasource.dukes.mapper;

import com.healthapp.adapter.outbound.datasource.dukes.dto.DukesCompoundResponse;
import com.healthapp.domain.model.FoodPhytochemical;
import com.healthapp.domain.model.Phytochemical;
import com.healthapp.domain.port.outbound.PhytochemicalRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Mapper for extracting and linking phytochemicals from Duke's compound data.
 * Story 1.6: Duke's Source Adapter
 */
@Component
public class DukesPhytochemicalMapper {

    private static final Logger logger = LoggerFactory.getLogger(DukesPhytochemicalMapper.class);

    private final PhytochemicalRepository phytochemicalRepository;

    public DukesPhytochemicalMapper(PhytochemicalRepository phytochemicalRepository) {
        this.phytochemicalRepository = phytochemicalRepository;
    }

    /**
     * Extract phytochemical from Duke's compound data and create domain association.
     *
     * @param compound Duke's compound response
     * @param source source identifier (e.g., "DUKE")
     * @param amount compound amount (from plant association)
     * @param unit unit of measurement
     * @param extractionDate extraction date/time
     * @return FoodPhytochemical domain object
     */
    public FoodPhytochemical extractPhytochemical(
        DukesCompoundResponse compound,
        String source,
        Double amount,
        String unit,
        LocalDateTime extractionDate) {

        if (compound == null || compound.getCompoundName() == null) {
            return null;
        }

        try {
            String code = generateCode(compound.getCompoundName());

            // Find or create phytochemical
            Phytochemical phyto = phytochemicalRepository.findByCode(code)
                .orElseGet(() -> {
                    String desc = String.format("Extracted from Duke's. Activity: %s, Formula: %s",
                        compound.getActivity() != null ? compound.getActivity() : "unknown",
                        compound.getChemicalFormula() != null ? compound.getChemicalFormula() : "unknown");
                    return phytochemicalRepository.save(
                        new Phytochemical(code, compound.getCompoundName(), desc)
                    );
                });

            // Create association
            FoodPhytochemical fp = new FoodPhytochemical();
            fp.setPhytochemical(phyto);
            fp.setAmount(amount);
            fp.setUnit(unit);
            fp.setSource(source);
            fp.setExtractionDate(extractionDate);

            return fp;

        } catch (Exception e) {
            logger.warn("Failed to extract phytochemical '{}': {}",
                compound.getCompoundName(), e.getMessage());
            return null;
        }
    }

    /**
     * Generate a code from compound name.
     * Code is used as unique identifier in database.
     * Format: UPPERCASE_UNDERSCORED, max 50 chars
     */
    private String generateCode(String name) {
        if (name == null || name.isEmpty()) {
            return "UNKNOWN";
        }

        return name.toUpperCase()
            .replaceAll("[^A-Z0-9]+", "_")
            .replaceAll("^_+|_+$", "")
            .substring(0, Math.min(name.length(), 50));
    }
}
