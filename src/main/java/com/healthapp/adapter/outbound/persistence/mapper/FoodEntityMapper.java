package com.healthapp.adapter.outbound.persistence.mapper;

import com.healthapp.domain.model.Food;
import com.healthapp.adapter.outbound.persistence.entity.FoodEntity;
import org.springframework.stereotype.Component;

/**
 * Mapper for converting between domain Food and JPA FoodEntity.
 * This is the anti-corruption layer between domain and infrastructure.
 * Story 1.3: Extended to support FoodNutrient mapping.
 * Story 1.6: Extended to support FoodPhytochemical mapping.
 */
@Component
public class FoodEntityMapper {

    private final FoodNutrientEntityMapper foodNutrientEntityMapper;
    private final FoodPhytochemicalEntityMapper foodPhytochemicalEntityMapper;

    public FoodEntityMapper(FoodNutrientEntityMapper foodNutrientEntityMapper,
                           FoodPhytochemicalEntityMapper foodPhytochemicalEntityMapper) {
        this.foodNutrientEntityMapper = foodNutrientEntityMapper;
        this.foodPhytochemicalEntityMapper = foodPhytochemicalEntityMapper;
    }

    /**
     * Convert domain Food to JPA FoodEntity for persistence.
     * Story 1.3: Now includes nutrient cascade.
     * Story 1.6: Now includes phytochemical cascade.
     */
    public FoodEntity toEntity(Food domain) {
        if (domain == null) {
            return null;
        }

        FoodEntity entity = new FoodEntity();
        entity.setId(domain.getId());
        entity.setName(domain.getName());
        entity.setSource(domain.getSource());
        entity.setExtractionDate(domain.getExtractionDate());
        entity.setMetadata(domain.getMetadata());

        // Story 1.3: Map nutrients
        if (domain.getNutrients() != null && !domain.getNutrients().isEmpty()) {
            var nutrientEntities = foodNutrientEntityMapper.toEntityList(domain.getNutrients(), entity);
            nutrientEntities.forEach(entity::addNutrient);
        }

        // Story 1.6: Map phytochemicals
        if (domain.getPhytochemicals() != null && !domain.getPhytochemicals().isEmpty()) {
            var phytoEntities = foodPhytochemicalEntityMapper.toEntityList(domain.getPhytochemicals());
            phytoEntities.forEach(entity::addPhytochemical);
        }

        return entity;
    }

    /**
     * Convert JPA FoodEntity to domain Food.
     * Story 1.3: Now includes nutrient mapping.
     * Story 1.6: Now includes phytochemical mapping.
     */
    public Food toDomain(FoodEntity entity) {
        if (entity == null) {
            return null;
        }

        Food food = new Food(
            entity.getId(),
            entity.getName(),
            entity.getSource(),
            entity.getExtractionDate(),
            entity.getMetadata()
        );

        // Story 1.3: Map nutrients
        if (entity.getNutrients() != null && !entity.getNutrients().isEmpty()) {
            var nutrients = foodNutrientEntityMapper.toDomainList(entity.getNutrients());
            food.setNutrients(nutrients);
        }

        // Story 1.6: Map phytochemicals
        if (entity.getPhytochemicals() != null && !entity.getPhytochemicals().isEmpty()) {
            var phytochemicals = foodPhytochemicalEntityMapper.toDomainList(entity.getPhytochemicals());
            food.setPhytochemicals(phytochemicals);
        }

        return food;
    }
}
