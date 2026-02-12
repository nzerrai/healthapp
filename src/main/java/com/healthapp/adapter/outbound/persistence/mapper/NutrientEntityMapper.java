package com.healthapp.adapter.outbound.persistence.mapper;

import com.healthapp.adapter.outbound.persistence.entity.NutrientEntity;
import com.healthapp.domain.model.Nutrient;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper between Nutrient domain model and NutrientEntity persistence model.
 * This is an ADAPTER layer component.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 */
@Component
public class NutrientEntityMapper {

    /**
     * Convert domain Nutrient to NutrientEntity.
     * @param nutrient domain model
     * @return JPA entity
     */
    public NutrientEntity toEntity(Nutrient nutrient) {
        if (nutrient == null) {
            return null;
        }

        NutrientEntity entity = new NutrientEntity();
        entity.setId(nutrient.getId());
        entity.setName(nutrient.getName());
        entity.setUnit(nutrient.getUnit());
        entity.setInfoodsCode(nutrient.getInfoodsCode());
        entity.setCreatedAt(nutrient.getCreatedAt());

        return entity;
    }

    /**
     * Convert NutrientEntity to domain Nutrient.
     * @param entity JPA entity
     * @return domain model
     */
    public Nutrient toDomain(NutrientEntity entity) {
        if (entity == null) {
            return null;
        }

        return new Nutrient(
            entity.getId(),
            entity.getName(),
            entity.getUnit(),
            entity.getInfoodsCode(),
            entity.getCreatedAt()
        );
    }

    /**
     * Convert list of domain Nutrients to list of NutrientEntities.
     * @param nutrients domain models
     * @return JPA entities
     */
    public List<NutrientEntity> toEntityList(List<Nutrient> nutrients) {
        if (nutrients == null) {
            return List.of();
        }

        return nutrients.stream()
            .map(this::toEntity)
            .collect(Collectors.toList());
    }

    /**
     * Convert list of NutrientEntities to list of domain Nutrients.
     * @param entities JPA entities
     * @return domain models
     */
    public List<Nutrient> toDomainList(List<NutrientEntity> entities) {
        if (entities == null) {
            return List.of();
        }

        return entities.stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }
}
