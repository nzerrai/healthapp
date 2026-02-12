package com.healthapp.domain.service;

import com.healthapp.domain.model.ExtractionJob;
import com.healthapp.domain.model.ExtractionStatus;
import com.healthapp.domain.port.outbound.ExtractionJobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pure domain unit tests for ExtractionJobManagementService
 * NO Spring dependencies - tests business logic in isolation
 */
class ExtractionJobManagementServiceTest {

    private ExtractionJobRepository mockRepository;
    private ExtractionJobManagementService service;

    @BeforeEach
    void setUp() {
        mockRepository = Mockito.mock(ExtractionJobRepository.class);
        service = new ExtractionJobManagementService(mockRepository);
    }

    @Test
    @DisplayName("Should create job successfully with valid data")
    void shouldCreateJobSuccessfully() {
        // Given
        ExtractionJob job = new ExtractionJob("USDA", ExtractionStatus.IN_PROGRESS, LocalDateTime.now());
        ExtractionJob savedJob = new ExtractionJob(1L, "USDA", ExtractionStatus.IN_PROGRESS,
                LocalDateTime.now(), null, null, "1.0", 0, 0, null);
        when(mockRepository.save(any(ExtractionJob.class))).thenReturn(savedJob);

        // When
        ExtractionJob result = service.createJob(job);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(mockRepository, times(1)).save(job);
    }

    @Test
    @DisplayName("Should throw exception when creating job with null object")
    void shouldThrowExceptionWhenCreatingNullJob() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.createJob(null)
        );
        assertEquals("ExtractionJob cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when creating job with blank source")
    void shouldThrowExceptionWhenCreatingJobWithBlankSource() {
        // Given
        ExtractionJob job = new ExtractionJob(null, "", ExtractionStatus.IN_PROGRESS,
                LocalDateTime.now(), null, null, null, 0, 0, null);

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.createJob(job)
        );
        assertEquals("ExtractionJob source is required", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when creating job with invalid source")
    void shouldThrowExceptionWhenCreatingJobWithInvalidSource() {
        // Given
        ExtractionJob job = new ExtractionJob(null, "INVALID", ExtractionStatus.IN_PROGRESS,
                LocalDateTime.now(), null, null, null, 0, 0, null);

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.createJob(job)
        );
        assertTrue(exception.getMessage().contains("Invalid source"));
    }

    @Test
    @DisplayName("Should throw exception when creating job without status")
    void shouldThrowExceptionWhenCreatingJobWithoutStatus() {
        // Given
        ExtractionJob job = new ExtractionJob(null, "USDA", null,
                LocalDateTime.now(), null, null, null, 0, 0, null);

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.createJob(job)
        );
        assertEquals("ExtractionJob status is required", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when creating job without start time")
    void shouldThrowExceptionWhenCreatingJobWithoutStartTime() {
        // Given
        ExtractionJob job = new ExtractionJob(null, "USDA", ExtractionStatus.IN_PROGRESS,
                null, null, null, null, 0, 0, null);

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.createJob(job)
        );
        assertEquals("ExtractionJob start time is required", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when creating job with version exceeding 20 characters")
    void shouldThrowExceptionWhenCreatingJobWithTooLongVersion() {
        // Given
        String longVersion = "1".repeat(21);
        ExtractionJob job = new ExtractionJob(null, "USDA", ExtractionStatus.IN_PROGRESS,
                LocalDateTime.now(), null, null, longVersion, 0, 0, null);

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.createJob(job)
        );
        assertEquals("Version must not exceed 20 characters", exception.getMessage());
    }

    @Test
    @DisplayName("Should update job successfully")
    void shouldUpdateJobSuccessfully() {
        // Given
        ExtractionJob job = new ExtractionJob(1L, "USDA", ExtractionStatus.COMPLETED,
                LocalDateTime.now().minusHours(1), LocalDateTime.now(), null, "1.0", 100, 0, 3600000L);
        when(mockRepository.save(any(ExtractionJob.class))).thenReturn(job);

        // When
        ExtractionJob result = service.updateJob(job);

        // Then
        assertNotNull(result);
        assertEquals(ExtractionStatus.COMPLETED, result.getStatus());
        verify(mockRepository, times(1)).save(job);
    }

    @Test
    @DisplayName("Should throw exception when updating job without ID")
    void shouldThrowExceptionWhenUpdatingJobWithoutId() {
        // Given
        ExtractionJob job = new ExtractionJob("USDA", ExtractionStatus.IN_PROGRESS, LocalDateTime.now());

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.updateJob(job)
        );
        assertEquals("ExtractionJob ID is required for update", exception.getMessage());
    }

    @Test
    @DisplayName("Should get job by ID successfully")
    void shouldGetJobByIdSuccessfully() {
        // Given
        Long jobId = 1L;
        ExtractionJob job = new ExtractionJob(jobId, "USDA", ExtractionStatus.IN_PROGRESS,
                LocalDateTime.now(), null, null, "1.0", 0, 0, null);
        when(mockRepository.findById(jobId)).thenReturn(Optional.of(job));

        // When
        Optional<ExtractionJob> result = service.getJobById(jobId);

        // Then
        assertTrue(result.isPresent());
        assertEquals("USDA", result.get().getSource());
        verify(mockRepository, times(1)).findById(jobId);
    }

    @Test
    @DisplayName("Should throw exception when getting job with null ID")
    void shouldThrowExceptionWhenGettingJobWithNullId() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.getJobById(null)
        );
        assertEquals("ExtractionJob ID cannot be null", exception.getMessage());
    }

    @Test
    @DisplayName("Should get all jobs successfully")
    void shouldGetAllJobsSuccessfully() {
        // Given
        List<ExtractionJob> jobs = Arrays.asList(
            new ExtractionJob(1L, "USDA", ExtractionStatus.COMPLETED,
                    LocalDateTime.now(), LocalDateTime.now(), null, "1.0", 100, 0, 3600000L),
            new ExtractionJob(2L, "CIQUAL", ExtractionStatus.IN_PROGRESS,
                    LocalDateTime.now(), null, null, "1.0", 0, 0, null)
        );
        when(mockRepository.findAll()).thenReturn(jobs);

        // When
        List<ExtractionJob> result = service.getAllJobs();

        // Then
        assertEquals(2, result.size());
        verify(mockRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get jobs by source with pagination successfully")
    void shouldGetJobsBySourceWithPaginationSuccessfully() {
        // Given
        String source = "USDA";
        List<ExtractionJob> jobs = Collections.singletonList(
            new ExtractionJob(1L, "USDA", ExtractionStatus.COMPLETED,
                    LocalDateTime.now(), LocalDateTime.now(), null, "1.0", 100, 0, 3600000L)
        );
        when(mockRepository.findBySource(source, 0, 10)).thenReturn(jobs);

        // When
        List<ExtractionJob> result = service.getJobsBySource(source, 0, 10);

        // Then
        assertEquals(1, result.size());
        assertEquals("USDA", result.get(0).getSource());
        verify(mockRepository, times(1)).findBySource(source, 0, 10);
    }

    @Test
    @DisplayName("Should get jobs by status with pagination successfully")
    void shouldGetJobsByStatusWithPaginationSuccessfully() {
        // Given
        ExtractionStatus status = ExtractionStatus.COMPLETED;
        List<ExtractionJob> jobs = Collections.singletonList(
            new ExtractionJob(1L, "USDA", ExtractionStatus.COMPLETED,
                    LocalDateTime.now(), LocalDateTime.now(), null, "1.0", 100, 0, 3600000L)
        );
        when(mockRepository.findByStatus(status, 0, 10)).thenReturn(jobs);

        // When
        List<ExtractionJob> result = service.getJobsByStatus(status, 0, 10);

        // Then
        assertEquals(1, result.size());
        assertEquals(ExtractionStatus.COMPLETED, result.get(0).getStatus());
        verify(mockRepository, times(1)).findByStatus(status, 0, 10);
    }

    @Test
    @DisplayName("Should throw exception when getting jobs by null source")
    void shouldThrowExceptionWhenGettingJobsByNullSource() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.getJobsBySource(null, 0, 10)
        );
        assertEquals("Source is required", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when getting jobs by null status")
    void shouldThrowExceptionWhenGettingJobsByNullStatus() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.getJobsByStatus(null, 0, 10)
        );
        assertEquals("Status is required", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when getting jobs with negative page number")
    void shouldThrowExceptionWhenGettingJobsWithNegativePage() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.getJobsBySource("USDA", -1, 10)
        );
        assertEquals("Page number cannot be negative", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw exception when getting jobs with zero page size")
    void shouldThrowExceptionWhenGettingJobsWithZeroPageSize() {
        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> service.getJobsByStatus(ExtractionStatus.COMPLETED, 0, 0)
        );
        assertEquals("Page size must be positive", exception.getMessage());
    }
}
