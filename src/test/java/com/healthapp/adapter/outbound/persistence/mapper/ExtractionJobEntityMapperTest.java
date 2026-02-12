package com.healthapp.adapter.outbound.persistence.mapper;

import com.healthapp.adapter.outbound.persistence.entity.ExtractionJobEntity;
import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.domain.model.ExtractionStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ExtractionJobEntityMapper
 * Tests the anti-corruption layer between domain and infrastructure
 */
class ExtractionJobEntityMapperTest {

    @Test
    @DisplayName("Should convert domain ExtractionJob to ExtractionJobEntity successfully")
    void shouldConvertDomainToEntity() {
        // Given
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = startTime.plusHours(1);
        ExtractionJob domain = new ExtractionJob(1L, "USDA", ExtractionStatus.COMPLETED,
                startTime, endTime, null, "1.0", 100, 5, 3600000L);

        // When
        ExtractionJobEntity entity = ExtractionJobEntityMapper.toEntity(domain);

        // Then
        assertNotNull(entity);
        assertEquals(1L, entity.getId());
        assertEquals("USDA", entity.getSource());
        assertEquals(ExtractionStatus.COMPLETED, entity.getStatus());
        assertEquals(startTime, entity.getStartTime());
        assertEquals(endTime, entity.getEndTime());
        assertNull(entity.getErrorLog());
        assertEquals("1.0", entity.getVersion());
    }

    @Test
    @DisplayName("Should convert ExtractionJobEntity to domain ExtractionJob successfully")
    void shouldConvertEntityToDomain() {
        // Given
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = startTime.plusHours(1);
        ExtractionJobEntity entity = new ExtractionJobEntity();
        entity.setId(1L);
        entity.setSource("USDA");
        entity.setStatus(ExtractionStatus.COMPLETED);
        entity.setStartTime(startTime);
        entity.setEndTime(endTime);
        entity.setErrorLog("Error message");
        entity.setVersion("1.0");

        // When
        ExtractionJob domain = ExtractionJobEntityMapper.toDomain(entity);

        // Then
        assertNotNull(domain);
        assertEquals(1L, domain.getId());
        assertEquals("USDA", domain.getSource());
        assertEquals(ExtractionStatus.COMPLETED, domain.getStatus());
        assertEquals(startTime, domain.getStartTime());
        assertEquals(endTime, domain.getEndTime());
        assertEquals("Error message", domain.getErrorLog());
        assertEquals("1.0", domain.getVersion());
    }

    @Test
    @DisplayName("Should return null when converting null domain ExtractionJob to entity")
    void shouldReturnNullWhenConvertingNullDomainToEntity() {
        // When
        ExtractionJobEntity entity = ExtractionJobEntityMapper.toEntity(null);

        // Then
        assertNull(entity);
    }

    @Test
    @DisplayName("Should return null when converting null ExtractionJobEntity to domain")
    void shouldReturnNullWhenConvertingNullEntityToDomain() {
        // When
        ExtractionJob domain = ExtractionJobEntityMapper.toDomain(null);

        // Then
        assertNull(domain);
    }

    @Test
    @DisplayName("Should convert job in IN_PROGRESS status correctly")
    void shouldConvertJobInProgressStatus() {
        // Given
        LocalDateTime startTime = LocalDateTime.now();
        ExtractionJob domain = new ExtractionJob(1L, "CIQUAL", ExtractionStatus.IN_PROGRESS,
                startTime, null, null, "2.0", 0, 0, null);

        // When
        ExtractionJobEntity entity = ExtractionJobEntityMapper.toEntity(domain);

        // Then
        assertNotNull(entity);
        assertEquals(ExtractionStatus.IN_PROGRESS, entity.getStatus());
        assertNull(entity.getEndTime());
    }

    @Test
    @DisplayName("Should convert job in FAILED status with error log")
    void shouldConvertJobFailedStatusWithErrorLog() {
        // Given
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = startTime.plusMinutes(30);
        ExtractionJob domain = new ExtractionJob(1L, "PFAF", ExtractionStatus.FAILED,
                startTime, endTime, "Connection timeout", "1.5", 50, 10, 1800000L);

        // When
        ExtractionJobEntity entity = ExtractionJobEntityMapper.toEntity(domain);

        // Then
        assertNotNull(entity);
        assertEquals(ExtractionStatus.FAILED, entity.getStatus());
        assertEquals("Connection timeout", entity.getErrorLog());
    }

    @Test
    @DisplayName("Should roundtrip domain -> entity -> domain successfully")
    void shouldRoundtripDomainToEntityToDomain() {
        // Given
        LocalDateTime startTime = LocalDateTime.now();
        LocalDateTime endTime = startTime.plusHours(2);
        ExtractionJob originalDomain = new ExtractionJob(1L, "DUKE", ExtractionStatus.CANCELLED,
                startTime, endTime, "User cancelled", "3.0", 200, 15, 7200000L);

        // When
        ExtractionJobEntity entity = ExtractionJobEntityMapper.toEntity(originalDomain);
        ExtractionJob resultDomain = ExtractionJobEntityMapper.toDomain(entity);

        // Then
        assertEquals(originalDomain.getId(), resultDomain.getId());
        assertEquals(originalDomain.getSource(), resultDomain.getSource());
        assertEquals(originalDomain.getStatus(), resultDomain.getStatus());
        assertEquals(originalDomain.getStartTime(), resultDomain.getStartTime());
        assertEquals(originalDomain.getEndTime(), resultDomain.getEndTime());
        assertEquals(originalDomain.getErrorLog(), resultDomain.getErrorLog());
        assertEquals(originalDomain.getVersion(), resultDomain.getVersion());
    }
}
