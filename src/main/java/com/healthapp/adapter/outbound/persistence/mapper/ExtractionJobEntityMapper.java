package com.healthapp.adapter.outbound.persistence.mapper;

import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.adapter.outbound.persistence.entity.ExtractionJobEntity;

/**
 * Mapper for converting between domain ExtractionJob and JPA ExtractionJobEntity
 * This is the anti-corruption layer between domain and infrastructure
 */
public class ExtractionJobEntityMapper {

    /**
     * Convert domain ExtractionJob to JPA ExtractionJobEntity for persistence
     */
    public static ExtractionJobEntity toEntity(ExtractionJob domain) {
        if (domain == null) {
            return null;
        }

        ExtractionJobEntity entity = new ExtractionJobEntity();
        entity.setId(domain.getId());
        entity.setSource(domain.getSource());
        entity.setStatus(domain.getStatus());
        entity.setStartTime(domain.getStartTime());
        entity.setEndTime(domain.getEndTime());
        entity.setErrorLog(domain.getErrorLog());
        entity.setVersion(domain.getVersion());
        entity.setRecordsProcessed(domain.getRecordsProcessed());
        entity.setRecordsFailed(domain.getRecordsFailed());
        entity.setExecutionTimeMs(domain.getExecutionTimeMs());
        return entity;
    }

    /**
     * Convert JPA ExtractionJobEntity to domain ExtractionJob
     */
    public static ExtractionJob toDomain(ExtractionJobEntity entity) {
        if (entity == null) {
            return null;
        }

        return new ExtractionJob(
            entity.getId(),
            entity.getSource(),
            entity.getStatus(),
            entity.getStartTime(),
            entity.getEndTime(),
            entity.getErrorLog(),
            entity.getVersion(),
            entity.getRecordsProcessed(),
            entity.getRecordsFailed(),
            entity.getExecutionTimeMs()
        );
    }
}
