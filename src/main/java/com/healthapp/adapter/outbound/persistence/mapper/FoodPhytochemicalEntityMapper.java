package com.healthapp.adapter.outbound.persistence.mapper;

import com.healthapp.adapter.outbound.persistence.entity.FoodPhytochemicalEntity;
import com.healthapp.domain.model.FoodPhytochemical;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper between FoodPhytochemical domain model and FoodPhytochemicalEntity persistence model.
 * This is an ADAPTER layer component.
 * Story 1.4: USDA FoodData Central Source Adapter
 */
@Component
public class FoodPhytochemicalEntityMapper {

    private final PhytochemicalEntityMapper phytochemicalMapper;

    public FoodPhytochemicalEntityMapper(PhytochemicalEntityMapper phytochemicalMapper) {
        this.phytochemicalMapper = phytochemicalMapper;
    }

    /**
     * Convert domain FoodPhytochemical to FoodPhytochemicalEntity.
     * NOTE: FoodEntity is not set here - must be set by caller.
     */
    public FoodPhytochemicalEntity toEntity(FoodPhytochemical foodPhyto) {
        if (foodPhyto == null) {
            return null;
        }

        FoodPhytochemicalEntity entity = new FoodPhytochemicalEntity();
        entity.setId(foodPhyto.getId());
        // food is NOT set here - must be set by caller (avoid circular dependency)
        entity.setPhytochemical(phytochemicalMapper.toEntity(foodPhyto.getPhytochemical()));
        entity.setAmount(foodPhyto.getAmount());
        entity.setUnit(foodPhyto.getUnit());
        entity.setSource(foodPhyto.getSource());

        // Convert LocalDateTime to LocalDate for extraction_date
        if (foodPhyto.getExtractionDate() != null) {
            entity.setExtractionDate(foodPhyto.getExtractionDate().toLocalDate());
        }

        entity.setCreatedAt(foodPhyto.getCreatedAt());

        return entity;
    }

    /**
     * Convert FoodPhytochemicalEntity to domain FoodPhytochemical.
     */
    public FoodPhytochemical toDomain(FoodPhytochemicalEntity entity) {
        if (entity == null) {
            return null;
        }

        // Convert LocalDate to LocalDateTime for extractionDate
        var extractionDateTime = entity.getExtractionDate() != null
            ? entity.getExtractionDate().atStartOfDay()
            : null;

        return new FoodPhytochemical(
            entity.getId(),
            phytochemicalMapper.toDomain(entity.getPhytochemical()),
            entity.getAmount(),
            entity.getUnit(),
            entity.getSource(),
            extractionDateTime,
            entity.getCreatedAt()
        );
    }

    /**
     * Convert list of domain FoodPhytochemicals to list of FoodPhytochemicalEntities.
     */
    public List<FoodPhytochemicalEntity> toEntityList(List<FoodPhytochemical> foodPhytos) {
        if (foodPhytos == null) {
            return List.of();
        }

        return foodPhytos.stream()
            .map(this::toEntity)
            .collect(Collectors.toList());
    }

    /**
     * Convert list of FoodPhytochemicalEntities to list of domain FoodPhytochemicals.
     */
    public List<FoodPhytochemical> toDomainList(List<FoodPhytochemicalEntity> entities) {
        if (entities == null) {
            return List.of();
        }

        return entities.stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }
}
