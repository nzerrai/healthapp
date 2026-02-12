package com.healthapp.adapter.outbound.persistence.mapper;

import com.healthapp.adapter.outbound.persistence.entity.FoodEntity;
import com.healthapp.adapter.outbound.persistence.entity.FoodNutrientEntity;
import com.healthapp.adapter.outbound.persistence.entity.NutrientEntity;
import com.healthapp.domain.model.FoodNutrient;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper between FoodNutrient domain model and FoodNutrientEntity persistence model.
 * This is an ADAPTER layer component.
 * Story 1.3: CIQUAL-ANSES Source Adapter
 */
@Component
public class FoodNutrientEntityMapper {

    private final NutrientEntityMapper nutrientEntityMapper;

    public FoodNutrientEntityMapper(NutrientEntityMapper nutrientEntityMapper) {
        this.nutrientEntityMapper = nutrientEntityMapper;
    }

    /**
     * Convert domain FoodNutrient to FoodNutrientEntity.
     * Note: FoodEntity must be provided separately since FoodNutrient doesn't hold full Food reference.
     *
     * @param foodNutrient domain model
     * @param foodEntity the food entity to link to
     * @return JPA entity
     */
    public FoodNutrientEntity toEntity(FoodNutrient foodNutrient, FoodEntity foodEntity) {
        if (foodNutrient == null) {
            return null;
        }

        FoodNutrientEntity entity = new FoodNutrientEntity();
        entity.setId(foodNutrient.getId());
        entity.setFood(foodEntity);
        entity.setNutrient(nutrientEntityMapper.toEntity(foodNutrient.getNutrient()));
        entity.setValue(foodNutrient.getValue());
        entity.setSource(foodNutrient.getSource());
        entity.setConfidence(foodNutrient.getConfidence());
        entity.setCreatedAt(foodNutrient.getCreatedAt());

        return entity;
    }

    /**
     * Convert FoodNutrientEntity to domain FoodNutrient.
     * @param entity JPA entity
     * @return domain model
     */
    public FoodNutrient toDomain(FoodNutrientEntity entity) {
        if (entity == null) {
            return null;
        }

        return new FoodNutrient(
            entity.getId(),
            nutrientEntityMapper.toDomain(entity.getNutrient()),
            entity.getValue(),
            entity.getSource(),
            entity.getConfidence(),
            entity.getCreatedAt()
        );
    }

    /**
     * Convert list of domain FoodNutrients to list of FoodNutrientEntities.
     * @param foodNutrients domain models
     * @param foodEntity the food entity to link to
     * @return JPA entities
     */
    public List<FoodNutrientEntity> toEntityList(List<FoodNutrient> foodNutrients, FoodEntity foodEntity) {
        if (foodNutrients == null) {
            return List.of();
        }

        return foodNutrients.stream()
            .map(fn -> toEntity(fn, foodEntity))
            .collect(Collectors.toList());
    }

    /**
     * Convert list of FoodNutrientEntities to list of domain FoodNutrients.
     * @param entities JPA entities
     * @return domain models
     */
    public List<FoodNutrient> toDomainList(List<FoodNutrientEntity> entities) {
        if (entities == null) {
            return List.of();
        }

        return entities.stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }
}
