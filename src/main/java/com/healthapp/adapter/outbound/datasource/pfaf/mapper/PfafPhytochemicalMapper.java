package com.healthapp.adapter.outbound.datasource.pfaf.mapper;

import com.healthapp.adapter.outbound.datasource.pfaf.dto.PfafPhytochemicalData;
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
 * Mapper for extracting and linking phytochemicals from PFAF data.
 * Story 1.6: PFAF Source Adapter
 */
@Component
public class PfafPhytochemicalMapper {

    private static final Logger logger = LoggerFactory.getLogger(PfafPhytochemicalMapper.class);

    private final PhytochemicalRepository phytochemicalRepository;

    public PfafPhytochemicalMapper(PhytochemicalRepository phytochemicalRepository) {
        this.phytochemicalRepository = phytochemicalRepository;
    }

    /**
     * Extract phytochemicals from PFAF data and create domain associations.
     *
     * @param pfafData PFAF phytochemical data
     * @param source source identifier (e.g., "PFAF")
     * @param extractionDate extraction date/time
     * @return list of FoodPhytochemical domain objects
     */
    public List<FoodPhytochemical> extractPhytochemicals(
        List<PfafPhytochemicalData> pfafData,
        String source,
        LocalDateTime extractionDate) {

        List<FoodPhytochemical> result = new ArrayList<>();

        if (pfafData == null || pfafData.isEmpty()) {
            return result;
        }

        for (PfafPhytochemicalData data : pfafData) {
            try {
                String code = generateCode(data.getName());

                // Find or create phytochemical
                Phytochemical phyto = phytochemicalRepository.findByCode(code)
                    .orElseGet(() -> {
                        String desc = String.format("Extracted from PFAF. Benefit: %s, Potency: %s",
                            data.getBenefitType() != null ? data.getBenefitType() : "unknown",
                            data.getPotencyLevel() != null ? data.getPotencyLevel() : "unknown");
                        return phytochemicalRepository.save(
                            new Phytochemical(code, data.getName(), desc)
                        );
                    });

                // Create association
                FoodPhytochemical fp = new FoodPhytochemical();
                fp.setPhytochemical(phyto);
                fp.setAmount(data.getAmount());
                fp.setUnit(data.getUnit());
                fp.setSource(source);
                fp.setExtractionDate(extractionDate);

                result.add(fp);

            } catch (Exception e) {
                logger.warn("Failed to extract phytochemical '{}': {}",
                    data.getName(), e.getMessage());
            }
        }

        return result;
    }

    /**
     * Generate a code from phytochemical name.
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
