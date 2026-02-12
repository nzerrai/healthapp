package com.healthapp.adapter.outbound.persistence.mapper;

import com.healthapp.adapter.outbound.persistence.entity.PhytochemicalEntity;
import com.healthapp.domain.model.Phytochemical;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper between Phytochemical domain model and PhytochemicalEntity persistence model.
 * This is an ADAPTER layer component.
 * Story 1.4: USDA FoodData Central Source Adapter
 */
@Component
public class PhytochemicalEntityMapper {

    /**
     * Convert domain Phytochemical to PhytochemicalEntity.
     */
    public PhytochemicalEntity toEntity(Phytochemical phytochemical) {
        if (phytochemical == null) {
            return null;
        }

        PhytochemicalEntity entity = new PhytochemicalEntity();
        entity.setId(phytochemical.getId());
        entity.setCode(phytochemical.getCode());
        entity.setName(phytochemical.getName());
        entity.setDescription(phytochemical.getDescription());
        entity.setCreatedAt(phytochemical.getCreatedAt());

        return entity;
    }

    /**
     * Convert PhytochemicalEntity to domain Phytochemical.
     */
    public Phytochemical toDomain(PhytochemicalEntity entity) {
        if (entity == null) {
            return null;
        }

        return new Phytochemical(
            entity.getId(),
            entity.getCode(),
            entity.getName(),
            entity.getDescription(),
            entity.getCreatedAt()
        );
    }

    /**
     * Convert list of domain Phytochemicals to list of PhytochemicalEntities.
     */
    public List<PhytochemicalEntity> toEntityList(List<Phytochemical> phytochemicals) {
        if (phytochemicals == null) {
            return List.of();
        }

        return phytochemicals.stream()
            .map(this::toEntity)
            .collect(Collectors.toList());
    }

    /**
     * Convert list of PhytochemicalEntities to list of domain Phytochemicals.
     */
    public List<Phytochemical> toDomainList(List<PhytochemicalEntity> entities) {
        if (entities == null) {
            return List.of();
        }

        return entities.stream()
            .map(this::toDomain)
            .collect(Collectors.toList());
    }
}
